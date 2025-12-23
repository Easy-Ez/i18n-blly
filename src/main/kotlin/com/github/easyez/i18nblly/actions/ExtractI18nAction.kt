package com.github.easyez.i18nblly.actions

import com.github.easyez.i18nblly.client.I18nClient
import com.github.easyez.i18nblly.dialogs.ExtractI18nDialog
import com.github.easyez.i18nblly.manager.TranslationManager
import com.github.easyez.i18nblly.settings.I18nSettingsState
import com.intellij.lang.ecmascript6.psi.ES6ImportDeclaration
import com.intellij.lang.javascript.psi.JSFile
import com.intellij.lang.javascript.psi.JSFunction
import com.intellij.lang.javascript.psi.JSLiteralExpression
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.project.Project
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiElement
import com.intellij.psi.util.PsiTreeUtil

class ExtractI18nAction : AnAction() {

    override fun getActionUpdateThread(): ActionUpdateThread {
        return ActionUpdateThread.BGT
    }

    override fun update(e: AnActionEvent) {
        val editor = e.getData(CommonDataKeys.EDITOR)
        val psiFile = e.getData(CommonDataKeys.PSI_FILE) as? JSFile
        
        if (editor == null || psiFile == null) {
            e.presentation.isEnabledAndVisible = false
            return
        }

        val literal = findStringLiteral(editor, psiFile)
        
        // 仅在光标处于字符串字面量时才显示
        e.presentation.isEnabledAndVisible = literal != null
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        val psiFile = e.getData(CommonDataKeys.PSI_FILE) as? JSFile ?: return

        val literal = findStringLiteral(editor, psiFile)
        val textToExtract: String
        val replacementRange: TextRange

        if (literal != null) {
            // 自动处理：如果是字符串字面量，提取其内容，并记录整个字面量的范围进行替换
            textToExtract = literal.stringValue ?: ""
            replacementRange = literal.textRange

            // 视觉反馈：更新编辑器中的选中区域，让用户直观看到将要提取的完整范围
            editor.selectionModel.setSelection(replacementRange.startOffset, replacementRange.endOffset)
        } else {
            // 退回到选中内容
            textToExtract = editor.selectionModel.selectedText ?: return
            replacementRange = TextRange(editor.selectionModel.selectionStart, editor.selectionModel.selectionEnd)
        }

        if (textToExtract.isEmpty()) return

        val dialog = ExtractI18nDialog(project, textToExtract)
        if (dialog.showAndGet()) {
            val key = dialog.getKey()
            val settings = I18nSettingsState.getInstance(project).state
            
            // 1. Remote creation (placeholder for now)
            I18nClient.createResource(settings.variantId, key, textToExtract, settings.selectedLanguage)

            // 2. Local cache update
            TranslationManager.getInstance(project).updateTranslation(key, textToExtract)

            // 3. Smart code replacement
            WriteCommandAction.runWriteCommandAction(project) {
                performSmartReplacement(project, editor, psiFile, key, replacementRange)
            }
        }
    }

    private fun findStringLiteral(editor: Editor, psiFile: JSFile): JSLiteralExpression? {
        val offset = editor.selectionModel.selectionStart
        val elementAtCaret = psiFile.findElementAt(offset) ?: return null
        val literal = PsiTreeUtil.getParentOfType(elementAtCaret, JSLiteralExpression::class.java)
        return if (literal != null && literal.isQuotedLiteral) literal else null
    }

    private fun performSmartReplacement(project: Project, editor: Editor, psiFile: JSFile, key: String, replacementRange: TextRange) {
        val elementAtCaret = psiFile.findElementAt(replacementRange.startOffset) ?: return

        // 1. Detect Context: React Component vs. Regular Module
        val containerFunction = PsiTreeUtil.getParentOfType(elementAtCaret, JSFunction::class.java)
        val isReactComponent = containerFunction != null &&
                (containerFunction.name?.firstOrNull()?.isUpperCase() == true)

        if (isReactComponent) {
            handleReactComponent(project, psiFile, containerFunction!!)
        } else {
            handleGenericModule(project, psiFile)
        }

        // 2. Value Replacement
        val isInsideJSX = isInsideJSXAttribute(elementAtCaret)
        val newText = if (isInsideJSX) "{t('$key')}" else "t('$key')"
        
        editor.document.replaceString(
            replacementRange.startOffset,
            replacementRange.endOffset,
            newText
        )
        
        PsiDocumentManager.getInstance(project).commitDocument(editor.document)
    }

    private fun isInsideJSXAttribute(element: PsiElement): Boolean {
        var curr: PsiElement? = element
        while (curr != null && curr !is JSFile) {
            // Using class name check to avoid direct dependency issues with JSX classes if they are not in classpath
            if (curr.javaClass.name.contains("JSXAttribute")) return true
            curr = curr.parent
        }
        return false
    }

    private fun handleReactComponent(project: Project, psiFile: JSFile, containerFunction: JSFunction) {
        // A. Import: import { useTranslation } from 'react-i18next';
        ensureImport(project, psiFile, "useTranslation", "react-i18next")

        // B. Hook: const { t } = useTranslation();
        val functionBody = containerFunction.block
        if (functionBody != null) {
            val text = functionBody.text
            if (!text.contains("useTranslation(")) {
                // Find the first element inside the block to preserve indentation or at least insert at start
                var firstActualElement: PsiElement? = functionBody.firstChild?.nextSibling
                while (firstActualElement != null && (firstActualElement is com.intellij.psi.PsiWhiteSpace || firstActualElement.text == "{")) {
                    firstActualElement = firstActualElement.nextSibling
                }

                val offset = firstActualElement?.textRange?.startOffset ?: (functionBody.textRange.startOffset + 1)
                
                val document = PsiDocumentManager.getInstance(project).getDocument(psiFile) ?: return
                val lineNum = document.getLineNumber(offset)
                val lineStart = document.getLineStartOffset(lineNum)
                val lineText = document.charsSequence.subSequence(lineStart, offset).toString()
                val indentation = lineText.takeWhile { it.isWhitespace() }
                
                val hookStatement = "const { t } = useTranslation();\n$indentation"
                document.insertString(offset, hookStatement)
                PsiDocumentManager.getInstance(project).commitDocument(document)
            }
        }
    }

    private fun handleGenericModule(project: Project, psiFile: JSFile) {
        // A. Import: import { t } from 'i18next';
        ensureImport(project, psiFile, "t", "i18next")
    }

    private fun ensureImport(project: Project, psiFile: JSFile, memberName: String, moduleName: String) {
        val imports = PsiTreeUtil.getChildrenOfType(psiFile, ES6ImportDeclaration::class.java) ?: emptyArray()

        for (imp in imports) {
            val fromClause = imp.fromClause
            val importedModule = fromClause?.referenceText?.trim('\'', '"')
            if (importedModule == moduleName) {
                if (imp.text.contains(memberName)) {
                    return 
                }
                
                // Try to merge into existing braces
                val importText = imp.text
                if (importText.contains("{") && importText.contains("}")) {
                    val braceIndex = importText.indexOf("}")
                    val offset = imp.textRange.startOffset + braceIndex
                    val document = PsiDocumentManager.getInstance(project).getDocument(psiFile)
                    document?.insertString(offset, ", $memberName")
                    document?.let { PsiDocumentManager.getInstance(project).commitDocument(it) }
                    return
                }
            }
        }

        // Add new import at the top
        val importStatement = "import { $memberName } from '$moduleName';\n"
        val document = PsiDocumentManager.getInstance(project).getDocument(psiFile)
        document?.insertString(0, importStatement)
        document?.let { PsiDocumentManager.getInstance(project).commitDocument(it) }
    }
}
