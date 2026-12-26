// SuiXie engine integration, modified 2026-12-26. SPDX-License-Identifier: AGPL-3.0-only
package io.github.ccch1mneyyy.dsh_app.runtime

/** Native tools, not prompts or executable snippets. Caller/scope fields never come from arguments. */
internal object NotebookCatalog {
    private fun spec(name: String, text: String, fields: String = ""): Map<String,Any?> {
        val schema = linkedMapOf<String,Any>()
        val required = mutableListOf<String>()
        fields.split(' ').filter { it.isNotBlank() }.forEach { token ->
            val key = token.substringBefore(':').removeSuffix("!")
            if ('!' in token) required.add(key)
            schema[key] = when(val type = token.substringAfter(':',"string")) {
                "ids", "refs", "rect", "ops", "blocks" -> mapOf("type" to "array", "items" to when (type) {
                    "refs" -> mapOf("type" to "string")
                    "ids" -> mapOf("type" to "integer")
                    "rect" -> mapOf("type" to "number")
                    "ops" -> mapOf("type" to "object", "additionalProperties" to true)
                    else -> mapOf("anyOf" to listOf(mapOf("type" to "string"),mapOf("type" to "object", "additionalProperties" to true)))
                })
                else -> mapOf("type" to type)
            }
        }
        return mapOf("name" to name, "description" to text, "inputSchema" to mapOf("type" to "object", "properties" to schema,
            "required" to required, "additionalProperties" to false))
    }
    private const val area = "book:integer scope rect:rect ids:ids chapterId moduleIds:refs"
    private const val scopes = "book 默认当前笔记。scope=all/visible/recent/selection，rect=[左,上,右,下]，ids 为对象编号，chapterId 和 moduleIds 为大纲里的字符串。"
    val tools = listOf(
        spec("canvas_context", "查看随写工作区、当前笔记、选区、视口和笔记偏好。style 为已继承的版式与字体，默认康奈尔。"),
        spec("material_list", "列出当前课程和上级共享资料。全部笔记工作区请先进入具体课程。"),
        spec("material_outline", "课件页数及已索引页面摘要，按 nextPage 继续，未识别页请用 material_read。", "id! page:integer"),
        spec("material_search", "按文字定位资料的页码，未 OCR 的扫描页需先读取。", "id! query! page:integer"),
        spec("material_read", "读取页码范围，本地按需识别扫描页并缓存。用 nextPage 继续。", "id! page!:integer end:integer ocr:boolean"),
        spec("material_crop", "查看教材原图，crop 可选归一化矩形。", "id! page!:integer crop:rect"),
        spec("figure_extract", "提取教材配图，返回可用于 blocks 的原图引用。", "id! page!:integer crop!:rect"),
        spec("study_context", "学习偏好及当前课程进度，按需读取一次。", "query"),
        spec("study_feedback", "仅记录用户本人明确说出的偏好或进度，quote 必须是用户原话。参考 suixie-memory。", "mode! key! quote! value global:boolean"),
        spec("diagram_draw", "按 suixie-circuit 绘制 blocks 中的 circuit 块，返回第 figure 幅图和可复用 solution。", "blocks!:blocks title figure:integer"),
        spec("solution_preview", "解题 blocks 含文字、公式、circuit。图在对话预览，再次查看仅传 solution 和 figure。", "blocks:blocks solution title figure:integer"),
        spec("solution_export", "完整解答生成离线 HTML。传 solution 或提供 blocks（可含 {solution:编号}），返回文件路径。有电路时可传 figure:1 同时预览首图。", "blocks:blocks solution title figure:integer"),
        spec("note_import", "分章保存，每批完成立刻调用。task 为本会话任务名，module 为本批唯一章节名，重试不变。首批新建传 name,path 或指定已有 book；后续批次自动关联并生成可确认草稿。", "task! module! blocks!:blocks revision:integer name path book:integer layout:object"),
        spec("task_status", "恢复任务，列出已保存及待确认的模块，按 nextOffset 分页。", "task! offset:integer"),
        spec("library_list", "列出工作区目录和笔记编号，query 按标题过滤，offset 分页。", "query offset:integer bin:boolean"),
        spec("library_search", "在授权笔记内搜索正文、公式和已识别的笔迹。按 nextOffset 继续。", "query! offset:integer"),
        spec("library_apply", "动作数组 actions，路径相对工作区。新建 {op:mkdir,path} 或 {op:create,name,path,blocks,layout}，可批量。修改先预览：rename(id,name)，move(id,path)，trash/restore(id)，star(id,value布尔)，copy/split/merge(ids,name,path)。移动、回收、恢复、收藏支持 ids。目录 renameFolder/moveFolder/trashFolder/dissolve 使用 path,name,to。", "actions!:ops"),
        spec("request_target", "仅在用户明确要求跨目录写入时请求用户选定本次目标，返回编号。", "purpose!"),
        spec("canvas_outline", "先查章、模块、配图数和 revision，按 nextOffset 分页。$scopes", "$area offset:integer"),
        spec("canvas_validate", "核对已保存画布局部的图文碰撞和图组完整性。$scopes", "$area offset:integer"),
        spec("canvas_arrange", "原生排版预览。operation=arrange/grid(columns 1到3)/move(dx,dy)/group/bind/ungroup/lock/unlock/alignLeft/alignRight/alignTop/alignBottom/centerX/centerY/spaceX/spaceY。整图用 figureIds。$scopes", "$area revision! operation! figureIds:ids columns:integer dx:number dy:number layout:object"),
        spec("canvas_read", "读取原文、对象和 revision，原生配图按整图返回，拆笔查看才传 detail=true。按 nextOffset 分页。$scopes", "$area offset:integer detail:boolean"),
        spec("canvas_capture", "查看笔迹、图片、数学推导或课件批注的局部高清图。$scopes",area),
        spec("canvas_ocr", "识别随写手写，结果需按需对照图像。$scopes", "$area offset:integer"),
        spec("document_pages", "列出已导入笔记的课件底页和对象 ID。", "book:integer"),
        spec("document_render", "按底页对象 id 读取原图，crop 为归一化矩形。", "book:integer id!:integer crop:rect"),
        spec("canvas_insert", "把可编辑内容追加到空白处，blocks 为中文、TeX、{role:course/chapter/section/module/cue/body/aside/footer/quote,text:正文}、widget/question/picture、{circuit:指令} 或 {html:单文件HTML源码}。电路优先 suixie-circuit 原生笔画。默认不传 layout，指定版式用 layout.template，见 suixie-layout。只生成预览。", "book:integer blocks!:blocks layout:object"),
        spec("canvas_edit", "实际原生对象操作。actions 整图只用一条 moveFigure(figureId,dx,dy)，批量改版用 canvas_arrange。每项含 tool：move(id,dx,dy)、scale、rotate、layer、delete、copy、recolor、replace、widget；line/arrow/box/ellipse/pen/brush/highlight 用 points:[[x,y],...] 和 color。先读取 revision。", "book:integer revision! actions!:ops"),
        spec("canvas_clear", "清空所指范围可编辑内容，保留课件底页。清空全本必须显式 scope=all。$scopes", "$area revision!"),
        spec("canvas_reflow", "原位排版指定对象，layout.template 见 suixie-layout，或 layout.mode=flow/columns/pairs；带 blocks 和 ids 替换指定文本。改写整章传 chapterId 和 blocks，章节标题开头，图与控件用单独块 {figureId:编号} 或 {keepId:编号}，保留全部原图与控件。$scopes", "$area revision! layout:object blocks:blocks figureIds:ids restyle:boolean"),
        spec("canvas_draft", "查询本会话生成的修改、保存状态或撤销回执。", "operationId!"),
        spec("note_export", "经用户同意导出已保存的可见笔记，format=pdf/a4/png/jpg/svg/suixie/note。", "book:integer format")
    )
}
