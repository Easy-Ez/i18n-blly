package com.github.easyez.i18nblly.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class I18nSimilarityUtilsTest {

    @Test
    fun testExactMatch() {
        val s = "保存成功"
        assertEquals(1.0, I18nSimilarityUtils.calculateCosineSimilarity(s, s), 0.00001)
    }

    @Test
    fun testCompletelyDifferent() {
        val s1 = "ABC"
        val s2 = "def"
        assertEquals(0.0, I18nSimilarityUtils.calculateCosineSimilarity(s1, s2), 0.00001)
    }

    @Test
    fun testPartialMatch() {
        val query = "保存"
        val target = "保存成功"
        val similarity = I18nSimilarityUtils.calculateCosineSimilarity(query, target)

        // "保存" 向量: {保:1, 存:1} -> 长度 sqrt(2)
        // "保存成功" 向量: {保:1, 存:1, 成:1, 功:1} -> 长度 sqrt(4) = 2
        // 点积: 1*1 + 1*1 = 2
        // 相似度: 2 / (sqrt(2) * 2) = 1 / sqrt(2) ≈ 0.707
        assertEquals(0.70710678118, similarity, 0.00001)
    }

    @Test
    fun testFuzzyMatch() {
        val s1 = "取消确认"
        val s2 = "确认取消"
        // 字符频率向量完全一致，余弦相似度应为 1.0 (忽略顺序)
        assertEquals(1.0, I18nSimilarityUtils.calculateCosineSimilarity(s1, s2), 0.00001)
    }

    @Test
    fun testWhitespace() {
        val s1 = "保存"
        val s2 = "  保  存  "
        // 应该忽略空格
        assertEquals(1.0, I18nSimilarityUtils.calculateCosineSimilarity(s1, s2), 0.00001)
    }

    @Test
    fun testCaseInsensitive() {
        val s1 = "Save"
        val s2 = "save"
        assertEquals(1.0, I18nSimilarityUtils.calculateCosineSimilarity(s1, s2), 0.00001)
    }

    @Test
    fun testMixedChineseAndEnglish() {
        val s1 = "Save 保存"
        val s2 = "save 成功"
        // tokens: s1=[save, 保, 存], s2=[save, 成, 功]
        // dotProduct: 1 (save)
        // mag1: sqrt(1^2 + 1^2 + 1^2) = sqrt(3)
        // mag2: sqrt(1^2 + 1^2 + 1^2) = sqrt(3)
        // sim: 1 / 3 = 0.33333
        assertEquals(0.33333333, I18nSimilarityUtils.calculateCosineSimilarity(s1, s2), 0.00001)
    }

    @Test
    fun testSimilarityThreshold() {
        val query = "确认"
        val target1 = "确认订单" // 2/sqrt(2)*sqrt(4) = 2/sqrt(8) ≈ 0.707
        val target2 = "请确认您的收货地址" // 2/sqrt(2)*sqrt(9) = 2/(1.414*3) ≈ 0.471

        val sim1 = I18nSimilarityUtils.calculateCosineSimilarity(query, target1)
        val sim2 = I18nSimilarityUtils.calculateCosineSimilarity(query, target2)

        assertTrue(sim1 > 0.6)
        assertTrue(sim2 < 0.6)
    }

    @Test
    fun testMultiWordQuery() {
        val query = "returns detail"
        val target1 = "Returns detail"
        val target2 = "Returns"
        val target3 = "Detail"
        val target4 = "Something else"

        val sim1 = I18nSimilarityUtils.calculateCosineSimilarity(query, target1)
        val sim2 = I18nSimilarityUtils.calculateCosineSimilarity(query, target2)
        val sim3 = I18nSimilarityUtils.calculateCosineSimilarity(query, target3)
        val sim4 = I18nSimilarityUtils.calculateCosineSimilarity(query, target4)

        // query: {returns: 1, detail: 1}, magnitude = sqrt(2)
        // target1: {returns: 1, detail: 1}, magnitude = sqrt(2), dotProduct = 2, sim = 1.0
        // target2: {returns: 1}, magnitude = 1, dotProduct = 1, sim = 1/sqrt(2) = 0.707
        // target3: {detail: 1}, magnitude = 1, dotProduct = 1, sim = 1/sqrt(2) = 0.707
        // target4: {}, magnitude = sqrt(2), dotProduct = 0, sim = 0.0

        assertEquals(1.0, sim1, 0.00001)
        assertEquals(0.70710678118, sim2, 0.00001)
        assertEquals(0.70710678118, sim3, 0.00001)
        assertEquals(0.0, sim4, 0.00001)
    }

    @Test
    fun testPluralMatch() {
        val query = "returns detail"
        val target = "Returns details"

        val sim = I18nSimilarityUtils.calculateCosineSimilarity(query, target)
        // 当前逻辑下：
        // query: {returns: 1, detail: 1}
        // target: {returns: 1, details: 1}
        // intersection: {returns}
        // sim = 1 / (sqrt(2) * sqrt(2)) = 0.5
        println("Similarity for 'returns detail' vs 'Returns details': $sim")
        assertTrue("Similarity should be reasonably high for plural forms", sim > 0.6)
    }

    @Test
    fun testIngSuffixMatch() {
        val query = "Go to AfterShip Track"
        val target = "Go to AfterShip Tracking"
        val sim = I18nSimilarityUtils.calculateCosineSimilarity(query, target)
        println("Similarity for '$query' vs '$target': $sim")
        assertTrue("Similarity should be >= 0.8 for tracking vs track", sim >= 0.8)
    }

    @Test
    fun testEdSuffixMatch() {
        val query = "item saved"
        val target = "Item save"
        val sim = I18nSimilarityUtils.calculateCosineSimilarity(query, target)
        println("Similarity for '$query' vs '$target': $sim")
        assertTrue("Similarity should be high for saved vs save", sim > 0.8)
    }

    @Test
    fun testCustom() {
        val query = "Create automated workflows that safeguard your business fr"
        val target =
            "Create automated workflows that safeguard your business from return policy abuse and fraudulent returns."
        val sim = I18nSimilarityUtils.calculateCosineSimilarity(query, target)
        println("Similarity for '$query' vs '$target': $sim")
        assertTrue("Similarity should be high for Custom", sim < 0.8)
    }
}
