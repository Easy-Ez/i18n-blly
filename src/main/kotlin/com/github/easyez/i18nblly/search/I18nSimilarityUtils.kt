package com.github.easyez.i18nblly.search

import kotlin.math.sqrt

object I18nSimilarityUtils {

    /**
     * 计算两个字符串之间的余弦相似度
     * 算法步骤：分词、建立词频映射、计算点积和模长、计算最终比值
     */
    fun calculateCosineSimilarity(s1: String, s2: String): Double {
        if (s1.isEmpty() || s2.isEmpty()) return 0.0
        if (s1.equals(s2, ignoreCase = true)) return 1.0

        // 1. 分词 (Tokenization)
        val tokens1 = tokenize(s1)
        val tokens2 = tokenize(s2)

        // 2. 建立词频映射 (Term Frequency Mapping)
        val vector1 = buildTermFrequencyMap(tokens1)
        val vector2 = buildTermFrequencyMap(tokens2)

        // 3. 计算点积和模长 (Dot Product and Magnitude)
        val dotProduct = calculateDotProduct(vector1, vector2)
        val magnitude1 = calculateMagnitude(vector1)
        val magnitude2 = calculateMagnitude(vector2)

        // 4. 计算最终比值
        if (magnitude1 == 0.0 || magnitude2 == 0.0) return 0.0
        return dotProduct / (magnitude1 * magnitude2)
    }

    /**
     * 分词逻辑：将字符串拆分为 Token 列表
     * 英文按单词切分，中文按字符切分
     */
    private fun tokenize(text: String): List<String> {
        val tokens = mutableListOf<String>()
        val currentWord = StringBuilder()
        
        val normalizedText = text.lowercase()
        for (char in normalizedText) {
            if (char.isLetterOrDigit()) {
                if (char.code < 128) {
                    // 拉丁字母和数字，视为单词的一部分
                    currentWord.append(char)
                } else {
                    // 非拉丁字符（如中文），每个字符作为一个 token
                    if (currentWord.isNotEmpty()) {
                        tokens.add(currentWord.toString())
                        currentWord.setLength(0)
                    }
                    tokens.add(char.toString())
                }
            } else {
                // 标点符号或空格，作为单词分隔符
                if (currentWord.isNotEmpty()) {
                    tokens.add(currentWord.toString())
                    currentWord.setLength(0)
                }
            }
        }
        if (currentWord.isNotEmpty()) {
            tokens.add(currentWord.toString())
        }
        return tokens
    }

    /**
     * 建立词频映射，并进行词干化/标准化处理
     */
    private fun buildTermFrequencyMap(tokens: List<String>): Map<String, Int> {
        val map = mutableMapOf<String, Int>()
        for (token in tokens) {
            val stemmed = stem(token)
            if (stemmed.isNotEmpty()) {
                map[stemmed] = map.getOrDefault(stemmed, 0) + 1
            }
        }
        return map
    }

    /**
     * 计算向量点积
     */
    private fun calculateDotProduct(v1: Map<String, Int>, v2: Map<String, Int>): Double {
        var dotProduct = 0.0
        val smallerMap = if (v1.size < v2.size) v1 else v2
        val largerMap = if (v1.size < v2.size) v2 else v1
        
        for ((token, count) in smallerMap) {
            val count2 = largerMap[token] ?: 0
            dotProduct += (count * count2).toDouble()
        }
        return dotProduct
    }

    /**
     * 计算向量模长 (Magnitude)
     */
    private fun calculateMagnitude(vector: Map<String, Int>): Double {
        var sum = 0.0
        for (count in vector.values) {
            sum += (count * count).toDouble()
        }
        return sqrt(sum)
    }

    /**
     * 词干提取 (Stemming)，用于处理英文常见的单复数、进行时、过去式等变化
     * 目的：使 "track" 和 "tracking"、"saved" 和 "save" 能够匹配
     */
    private fun stem(word: String): String {
        if (word.length <= 3) return word
        
        var result = word
        
        // 1. 处理复数
        if (result.endsWith("ies") && result.length > 4) {
            return result.substring(0, result.length - 3) + "y"
        }
        if (result.endsWith("es") && result.length > 4) {
            val base = result.substring(0, result.length - 2)
            if (base.endsWith("sh") || base.endsWith("ch") || base.endsWith("x") || base.endsWith("s") || base.endsWith("z")) {
                result = base
            }
        }
        if (result.endsWith("s") && !result.endsWith("ss") && !result.endsWith("us")) {
            result = result.substring(0, result.length - 1)
        }

        if (result.length <= 3) return result

        // 2. 处理 ing 和 ed
        if (result.endsWith("ing") && result.length > 5) {
            result = result.substring(0, result.length - 3)
        } else if (result.endsWith("ed") && result.length > 4) {
            result = result.substring(0, result.length - 2)
        }

        // 3. 处理末尾的 e (使其能与 ing/ed 结尾的词根匹配，例如 save, saved, saving 都归一化为 sav)
        if (result.endsWith("e") && result.length > 3) {
            result = result.substring(0, result.length - 1)
        }
        
        return result
    }
}
