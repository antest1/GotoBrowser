package com.antest1.gotobrowser.Helpers

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class K3dPatcherTest {

    private val syntheticMainJs = buildString {
        append("function getShipPath(a){return _0x1a2b(bar(0x0,parseInt(a)))}\n")
        append("var cfg={antialias:true};var app=new PIXI.Application(1200,720,cfg);\n")
        append("function breathe(){var s=Math.sin(t),k=0x1+0.012*(s);this.scale.set(k),this.y=this.baseY-1.5*s*1.8;}\n")
        append("function layout(){var _0x11aa=_0x22bb['a']['b'](_0x33cc),pad=123;foo(0x1eb,-0x58);const _0x44dd=10;}\n")
        append("function port(){var z=a/0x2,b=c/0x2,h=d=foo()-0x58;}\n")
        append("function save(){var o={'a':1,'skin_id':this['_skin']};}\n")
        append("function load(){null==this['_a']&&(this['_a']=1),this['_b']=2,null==this['_c']&&(this['_c']=3),this['_d']=4,done();}\n")
        append("class SoundOpt extends Base{constructor(){const _x=1;super(),this['_v']=new PIXI[(fn())](),this['_s']=new S(),this['_s']['p']['set'](0x4f,0xa4),a=new ToggleBtn(),this['_btn']['set'](0x5a,0x18e),init(0x26,0x18e),this['_t']['set'](0xc6,0x18e),end();}\n")
        append("dispose(){const _y=2;this['clear'](),this['a'](),this['a']=null,this['b'](),this['b']=null,this['c'](),this['c']=null,this['d'](),this['d']=null,this['e'](),this['e']=null,this['f'](),this['f']=null,this['g'](),this['g']=null,this['h'](),this['h']=null,this['i'](),this['i']=null,this['j'](),this['j']=null,this['k'](),this['k']=null}}\n")
    }

    @Test
    fun `applyMetadataPatches handles CRLF, multi-backtick fences, and literal dollar or backslash`() {
        val md = (
            "# Title\r\n" +
            "## patch: P1\r\n" +
            "Some explanation text.\r\n" +
            "```regex\r\n" +
            "(foo)\\(([^)]+)\\)\r\n" +
            "```\r\n" +
            "````js\r\n" +
            "{{1}}(\"$1/$2\", /a\\/b/g, `{{2}}`)\r\n" +
            "````\r\n" +
            "## append\r\n" +
            "```js\r\n" +
            "window.__done = true;\r\n" +
            "```\r\n"
        )

        val patched = K3dPatcher.applyMetadataPatches("foo(x\\$1)", md)
        assertEquals("foo(\"\$1/\$2\", /a\\/b/g, `x\\\$1`)\nwindow.__done = true;", patched)
    }

    @Test
    fun `applyMetadataPatches returns null when any patch does not match`() {
        val md = """
            ## patch: Missing
            ```regex
            THIS_WILL_NEVER_MATCH
            ```
            ```js
            nope
            ```
        """.trimIndent()

        assertNull(K3dPatcher.applyMetadataPatches("var a = 1;", md))
    }

    @Test
    fun `real metadata2_md applies all 11 patches and appends runtime`() {
        val metadataFile = File("/Users/laplamgor/projects/kantai3d-depth-maps/metadata2.md")
        if (!metadataFile.exists()) return

        val patched = K3dPatcher.applyMetadataPatches(syntheticMainJs, metadataFile.readText())
        assertNotNull("All 11 patches should match synthetic main.js", patched)
        assertTrue(patched!!.contains("window.sound_options = this,"))
        assertTrue(patched.contains("window.__k3d.createOptionsUI(window.sound_options, () => new ToggleBtn()),"))
        assertTrue(patched.contains("window.__k3d.initOptionsUI(this),"))
        assertTrue(patched.contains("window.__k3d.disposeOptionsUI(this);"))
        assertTrue(patched.contains("window.__k3d.saveOptions(this._sound);"))
        assertTrue(patched.contains("window.__k3d.loadOptions(this),"))
        assertTrue(patched.contains("window.displacementPath = (function ()"))
        assertTrue(patched.contains("window.pixiApp = new PIXI.Application"))
        assertTrue(patched.contains("window.charar"))
        assertTrue(patched.contains("window.charal ="))
        assertTrue(patched.contains("window.__k3d.onPortChara(this._chara);"))
        assertTrue(patched.contains("window.charasin"))
        assertTrue(patched.contains("PIXI.DepthPerspectiveFilter = new PIXI.Filter"))
    }
}
