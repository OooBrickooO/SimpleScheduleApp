package com.example.simpleschedule

import com.example.simpleschedule.domain.parsers.ZhengfangJsScripts
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ZhengfangJsScriptsTest {

    @Test
    fun injectedScriptsAvoidPrototypePatchedArrayMethods() {
        val scripts = listOf(
            "standard(sync=true)" to ZhengfangJsScripts.buildZhengfangImportJs("https://jwxt.cjlu.edu.cn/", true),
            "standard(sync=false)" to ZhengfangJsScripts.buildZhengfangImportJs("https://jwxt.cjlu.edu.cn/", false),
            "lzjtu(sync=true)" to ZhengfangJsScripts.buildZhengfangImportJs("https://jwxt.lzjtu.edu.cn/", true),
            "universalMobileFix" to ZhengfangJsScripts.UNIVERSAL_MOBILE_FIX_JS
        )

        val forbidden = listOf(".filter(", ".map(", ".forEach(", "Array.prototype.slice")
        for ((name, script) in scripts) {
            for (token in forbidden) {
                assertFalse("$name should not contain $token", script.contains(token))
            }
        }
    }

    @Test
    fun standardScriptGuardsQuerySelectorAndDefinesForEachItem() {
        val script = ZhengfangJsScripts.buildZhengfangImportJs("https://jwxt.cjlu.edu.cn/", true)
        assertTrue(script.contains("function forEachItem("))
        assertTrue(script.contains("typeof el.querySelector === 'function'"))
        assertTrue(script.contains("typeof el.querySelectorAll === 'function'"))
        assertTrue(script.contains("Object.prototype.hasOwnProperty.call(seen, key)"))
    }

    @Test
    fun syncCreditsInterpolatesBooleanInBothBranches() {
        val standardTrue = ZhengfangJsScripts.buildZhengfangImportJs("https://jwxt.cjlu.edu.cn/", true)
        val standardFalse = ZhengfangJsScripts.buildZhengfangImportJs("https://jwxt.cjlu.edu.cn/", false)
        assertTrue(standardTrue.contains("if (true) {"))
        assertTrue(standardFalse.contains("if (false) {"))

        val lzjtuTrue = ZhengfangJsScripts.buildZhengfangImportJs("https://jwxt.lzjtu.edu.cn/", true)
        val lzjtuFalse = ZhengfangJsScripts.buildZhengfangImportJs("https://jwxt.lzjtu.edu.cn/", false)
        assertTrue(lzjtuTrue.contains("if (true) {"))
        assertTrue(lzjtuFalse.contains("if (false) {"))
    }
}
