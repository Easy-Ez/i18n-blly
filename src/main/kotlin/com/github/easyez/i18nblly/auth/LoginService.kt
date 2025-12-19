package com.github.easyez.i18nblly.auth


import com.google.gson.JsonParser
import com.intellij.ide.BrowserUtil
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.progress.ProgressIndicator
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.progress.Task
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.Messages
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit

object LoginService {
    private const val PORT = 9999

    // 你的登录 URL
    private const val LOGIN_URL = "https://admin.automizely.org/infra/cli-login?redirect_uri=http://127.0.0.1:$PORT/"

    private val LOG = Logger.getInstance(LoginService::class.java)

    fun login(project: Project, onSuccess: () -> Unit) {
        // 在后台任务运行，防止卡死 IDE 界面
        ProgressManager.getInstance().run(object : Task.Backgroundable(project, "正在等待登录...", true) {
            override fun run(indicator: ProgressIndicator) {
                try {
                    // 1. 启动本地服务器
                    val server = startServer()

                    try {
                        // 2. 打开浏览器
                        indicator.text = "正在打开浏览器..."
                        BrowserUtil.browse(LOGIN_URL)

                        // 3. 等待结果 (设置 2 分钟超时)
                        indicator.text = "等待网页授权回调..."
                        val token = server.tokenFuture.get(120, TimeUnit.SECONDS)

                        // 4. 保存 Token
                        if (token.isNotEmpty()) {
                            CredentialManager.saveAccessToken(token)

                            // 回到 UI 线程提示成功
                            ApplicationManager.getApplication().invokeLater {
                                Messages.showInfoMessage("登录成功！可以下载文案了。", "成功")
                                onSuccess()
                            }
                        }
                    } finally {
                        // 5. 无论成功失败，都要关闭服务器，释放 9999 端口
                        server.httpServer.stop(0)
                        LOG.info("Local server stopped")
                    }

                } catch (e: Exception) {
                    LOG.error("Login failed", e)
                    ApplicationManager.getApplication().invokeLater {
                        Messages.showErrorDialog("登录流程出错: ${e.message}\n请确保 9999 端口未被占用。", "登录失败")
                    }
                }
            }
        })
    }

    // 定义一个简单的数据类来持有 Server 对象和 Future
    private data class ServerResult(val httpServer: HttpServer, val tokenFuture: CompletableFuture<String>)

    internal fun extractToken(query: String?, body: String?): String? {
        // 1. Try body (JSON)
        if (!body.isNullOrBlank()) {
            try {
                val json = JsonParser.parseString(body).asJsonObject
                val token = json.get("token")?.asString
                    ?: json.get("access_token")?.asString
                    ?: json.get("id_token")?.asString
                if (token != null) return token
            } catch (e: Exception) {
                LOG.debug("Failed to parse body as JSON: $body")
            }
        }

        // 2. Try query params
        if (!query.isNullOrBlank()) {
            val params = query.split("&").associate {
                val parts = it.split("=", limit = 2)
                val key = parts[0]
                val value = if (parts.size > 1) parts[1] else ""
                key to value
            }
            return params["token"] ?: params["access_token"] ?: params["id_token"] ?: params["code"]
        }

        return null
    }

    private fun startServer(): ServerResult {
        // 绑定 9999 端口
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", PORT), 0)
        val future = CompletableFuture<String>()

        // 监听根路径 "/"
        server.createContext("/") { exchange ->
            try {
                val method = exchange.requestMethod
                val path = exchange.requestURI.path
                val query = exchange.requestURI.query

                // 添加 CORS 响应头，允许跨域请求
                exchange.responseHeaders.add("Access-Control-Allow-Origin", "*")
                exchange.responseHeaders.add("Access-Control-Allow-Methods", "GET, POST, OPTIONS")
                exchange.responseHeaders.add("Access-Control-Allow-Headers", "Content-Type, Authorization")

                // 处理 CORS 预检请求 (Preflight)
                if (method.equals("OPTIONS", ignoreCase = true)) {
                    exchange.sendResponseHeaders(204, -1)
                    exchange.close()
                    return@createContext
                }

                // 忽略非根路径的请求（例如 /favicon.ico）
                if (path != "/") {
                    exchange.sendResponseHeaders(404, -1)
                    exchange.close()
                    return@createContext
                }

                val body = exchange.requestBody.bufferedReader(Charsets.UTF_8).use { it.readText() }
                LOG.info("Callback received. Method: $method, Query: $query, Body: ${if (body.length > 100) body.take(100) + "..." else body}")

                val token = extractToken(query, body)

                val responseText: String
                val statusCode: Int

                if (token != null) {
                    future.complete(token)
                    statusCode = 200
                    responseText =
                        "<h1>Login Success!</h1><p>You can close this page now.</p><script>window.close()</script>"
                } else {
                    // 如果是主路径的 GET/POST 但没找到 token，才报错
                    future.completeExceptionally(Exception("未在回调中找到 token。Method: $method, Query: $query, Body: $body"))
                    statusCode = 400
                    responseText = "<h1>Login Failed</h1><p>Missing token in parameters or body.</p>"
                }

                exchange.sendResponseHeaders(statusCode, responseText.toByteArray().size.toLong())
                exchange.responseBody.use { it.write(responseText.toByteArray()) }

            } catch (e: Exception) {
                LOG.error("Error handling callback", e)
                future.completeExceptionally(e)
            } finally {
                exchange.close()
            }
        }

        server.start()
        LOG.info("Listening on port $PORT...")
        return ServerResult(server, future)
    }
}