package com.taksssss.carone

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.view.View
import kotlin.math.min

/**
 * 手绘 24dp 矢量图标（工程无 res/，系统 drawable 为 Holo 造型）。
 * 按 24×24 网格布点后整体缩放；选中用 filled，图标本身设 importantForAccessibility=NO。
 */
internal class M3Icon(
    c: Context,
    private var kind: Int,
    private var selected: Boolean,
    private var tint: Int
) : View(c) {

    companion object {
        /** 房子：首页。 */
        const val HOME = 0

        /** 三条滑杆：设置（Material 的 `tune`，比齿轮在 24dp 下更清楚）。 */
        const val TUNE = 1

        /** 圆圈加 i：关于。 */
        const val INFO = 2

        /** 稿纸：日志。 */
        const val LOG = 3

        /** GitHub 仓库：官方标记，关于页项目入口。 */
        const val GITHUB = 9

        /** 上下双箭头：行尾就地弹候选；`›` 才是跳到另一页。 */
        const val UNFOLD = 7

        /** 右箭头：行尾「后面还有一层」，按 24 网格居中。 */
        const val CHEVRON = 8

        /** GitHub 官方标记（simple-icons，24×24 网格）；实心字形，不用自画的分叉图。 */
        private const val GITHUB_MARK =
            "M12 .297c-6.63 0-12 5.373-12 12 0 5.303 3.438 9.8 8.205 11.385.6.113.82-.258.82-.577 " +
                "0-.285-.01-1.04-.015-2.04-3.338.724-4.042-1.61-4.042-1.61C4.422 18.07 3.633 17.7 3.633 17.7 " +
                "c-1.087-.744.084-.729.084-.729 1.205.084 1.838 1.236 1.838 1.236 1.07 1.835 2.809 1.305 3.495.998 " +
                ".108-.776.417-1.305.76-1.605-2.665-.3-5.466-1.332-5.466-5.93 0-1.31.465-2.38 1.235-3.22 " +
                "-.135-.303-.54-1.523.105-3.176 0 0 1.005-.322 3.3 1.23.96-.267 1.98-.399 3-.405 " +
                "1.02.006 2.04.138 3 .405 2.28-1.552 3.285-1.23 3.285-1.23.645 1.653.24 2.873.12 3.176 " +
                ".765.84 1.23 1.91 1.23 3.22 0 4.61-2.805 5.625-5.475 5.92.42.36.81 1.096.81 2.22 " +
                "0 1.606-.015 2.896-.015 3.286 0 .315.21.69.825.57C20.565 22.092 24 17.592 24 12.297 " +
                "c0-6.627-5.373-12-12-12"
    }

    private val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val p = Path()
    private val hole = Path()

    /** GitHub 图标路径只解析一次，之后每帧直接 drawPath。 */
    private val githubPath: Path by lazy { SvgPath.build(GITHUB_MARK) }

    init {
        // 纯装饰：语义由底栏 item 的标签承担
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
        setWillNotDraw(false)
    }

    /** 换选中态或主题色。颜色没变就不重绘（底栏每次 refresh 都会调到这里）。 */
    fun set(kind: Int, selected: Boolean, tint: Int) {
        if (kind == this.kind && selected == this.selected && tint == this.tint) {
            return
        }
        this.kind = kind
        this.selected = selected
        this.tint = tint
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) {
            return
        }
        val s = min(w, h) / 24f
        canvas.save()
        canvas.translate((w - 24f * s) / 2f, (h - 24f * s) / 2f)
        canvas.scale(s, s)

        stroke.color = tint
        fill.color = tint
        // 选中态整条线粗一档，加上 filled 造型 —— 两条线索一起变，不靠颜色单独区分
        stroke.strokeWidth = if (selected) 2.1f else 1.7f

        when (kind) {
            HOME -> drawHome(canvas)
            TUNE -> drawTune(canvas)
            INFO -> drawInfo(canvas)
            LOG -> drawLog(canvas)
            UNFOLD -> drawUnfold(canvas)
            CHEVRON -> drawChevron(canvas)
            GITHUB -> drawGithub(canvas)
        }
        canvas.restore()
    }

    /** 房子：选中时实心（门挖空），未选中只描轮廓。 */
    private fun drawHome(canvas: Canvas) {
        p.reset()
        p.moveTo(3.6f, 10.6f)
        p.lineTo(12f, 3.8f)
        p.lineTo(20.4f, 10.6f)
        p.lineTo(20.4f, 20.2f)
        p.lineTo(3.6f, 20.2f)
        p.close()

        // 门：x 10..14，从底边往上 5.6
        hole.reset()
        hole.moveTo(10f, 20.2f)
        hole.lineTo(10f, 14.6f)
        hole.lineTo(14f, 14.6f)
        hole.lineTo(14f, 20.2f)
        hole.close()

        if (selected) {
            val body = Path()
            body.op(p, hole, Path.Op.DIFFERENCE)
            canvas.drawPath(body, fill)
        } else {
            canvas.drawPath(p, stroke)
            canvas.drawPath(hole, stroke)
        }
    }

    /** 三条滑杆 + 三个旋钮 —— Material 的 `tune`。 */
    private fun drawTune(canvas: Canvas) {
        val rows = floatArrayOf(6.6f, 12f, 17.4f)
        // 每行旋钮的横坐标：错开一点，读起来像「三个独立档位」
        val knobs = floatArrayOf(9.2f, 15f, 7.6f)
        for (i in rows.indices) {
            canvas.drawLine(3.4f, rows[i], 20.6f, rows[i], stroke)
            if (selected) {
                canvas.drawCircle(knobs[i], rows[i], 2.5f, fill)
            } else {
                canvas.drawCircle(knobs[i], rows[i], 2.3f, stroke)
            }
        }
    }

    /** 信息：圆环 + i。 */
    private fun drawInfo(canvas: Canvas) {
        canvas.drawCircle(12f, 12f, 8.4f, stroke)
        canvas.drawCircle(12f, 8.4f, if (selected) 1.35f else 1.2f, fill)
        canvas.drawLine(12f, 11.2f, 12f, 16.4f, stroke)
    }

    /** 日志：一张稿纸 + 三行字。 */
    private fun drawLog(canvas: Canvas) {
        p.reset()
        // 圆角矩形（四个角用 quadTo 近似）
        val l = 4.4f
        val t = 3.4f
        val r = 19.6f
        val b = 20.6f
        val k = 2.4f
        p.moveTo(l + k, t)
        p.lineTo(r - k, t)
        p.quadTo(r, t, r, t + k)
        p.lineTo(r, b - k)
        p.quadTo(r, b, r - k, b)
        p.lineTo(l + k, b)
        p.quadTo(l, b, l, b - k)
        p.lineTo(l, t + k)
        p.quadTo(l, t, l + k, t)
        p.close()
        if (selected) {
            // 实心底用 Path.op 差集减出三条线；透明线 / PorterDuff CLEAR 在此画不出来。
            val lines = Path()
            lines.addRect(8f, 8.5f, 16f, 10.1f, Path.Direction.CW)
            lines.addRect(8f, 12.1f, 16f, 13.7f, Path.Direction.CW)
            lines.addRect(8f, 15.7f, 13.4f, 17.3f, Path.Direction.CW)
            val body = Path()
            body.op(p, lines, Path.Op.DIFFERENCE)
            canvas.drawPath(body, fill)
        } else {
            canvas.drawPath(p, stroke)
            canvas.drawLine(8f, 9.4f, 16f, 9.4f, stroke)
            canvas.drawLine(8f, 13f, 16f, 13f, stroke)
            canvas.drawLine(8f, 16.6f, 13.4f, 16.6f, stroke)
        }
    }

    /** 上下双箭头（`unfold_more`）：只描边，笔宽固定 1.6，无选中态。 */
    private fun drawUnfold(canvas: Canvas) {
        stroke.strokeWidth = 1.6f
        p.reset()
        p.moveTo(7.4f, 9.8f)
        p.lineTo(12f, 5.4f)
        p.lineTo(16.6f, 9.8f)
        p.moveTo(7.4f, 14.2f)
        p.lineTo(12f, 18.6f)
        p.lineTo(16.6f, 14.2f)
        canvas.drawPath(p, stroke)
    }

    /** 右箭头：一笔折线，纵向严格居中（6.5 与 17.5 关于 12 对称）。 */
    private fun drawChevron(canvas: Canvas) {
        stroke.strokeWidth = 1.6f
        p.reset()
        p.moveTo(9.5f, 6.5f)
        p.lineTo(15f, 12f)
        p.lineTo(9.5f, 17.5f)
        canvas.drawPath(p, stroke)
    }

    /** GitHub 官方标记：字形本身就是实心的，选中态也不改造型，只随 tint 换色。 */
    private fun drawGithub(canvas: Canvas) {
        canvas.drawPath(githubPath, fill)
    }
}

/**
 * 迷你 SVG 路径解析器：把 pathData 转成 [Path]，支持 M/L/H/V/C/S/Q/T/Z（绝对+相对）。
 * 不支持圆弧（A/a）—— 复杂路径已离线拆成三次贝塞尔后再进源码。
 */
private object SvgPath {

    fun build(d: String): Path {
        val path = Path()
        var i = 0
        var x = 0f
        var y = 0f
        var subX = 0f          // 当前子路径起点（Z 要回到这里）
        var subY = 0f
        var ctrlX = 0f         // 上一条 C/S 的第二控制点（S 反射用）
        var ctrlY = 0f
        var ctrlOk = false     // 上一条是不是 C/S —— 不是的话 S 的首控制点就是当前点
        var qCtrlX = 0f        // 上一条 Q/T 的控制点（T 反射用）
        var qCtrlY = 0f
        var qOk = false        // 上一条是不是 Q/T
        var prev = ' '         // 上一条真实命令（隐式重复时要用）

        fun num(): Float {
            while (i < d.length && (d[i] == ' ' || d[i] == ',' || d[i] == '\n' || d[i] == '\r' || d[i] == '\t')) {
                i++
            }
            val st = i
            if (i < d.length && (d[i] == '-' || d[i] == '+')) i++
            while (i < d.length && d[i] in '0'..'9') i++
            if (i < d.length && d[i] == '.') {
                i++
                while (i < d.length && d[i] in '0'..'9') i++
            }
            if (i < d.length && (d[i] == 'e' || d[i] == 'E')) {
                var j = i + 1
                if (j < d.length && (d[j] == '-' || d[j] == '+')) j++
                if (j < d.length && d[j] in '0'..'9') {
                    i = j
                    while (i < d.length && d[i] in '0'..'9') i++
                }
            }
            val s = d.substring(st, i)
            return if (s.isEmpty() || s == "-" || s == "+") 0f else s.toFloat()
        }

        while (i < d.length) {
            while (i < d.length && (d[i] == ' ' || d[i] == ',' || d[i] == '\n' || d[i] == '\r' || d[i] == '\t')) {
                i++
            }
            if (i >= d.length) break
            val cmd: Char
            val ch = d[i]
            if (ch in 'A'..'Z' || ch in 'a'..'z') {
                cmd = ch
                i++
            } else {
                // 隐式重复：M 后面省略的命令是 L，m 后面是 l，其余重复上一条
                cmd = when (prev) {
                    'M' -> 'L'
                    'm' -> 'l'
                    else -> prev
                }
            }
            val rel = cmd in 'a'..'z'
            when (cmd) {
                'M', 'm' -> {
                    var nx = num()
                    var ny = num()
                    if (rel) {
                        nx += x
                        ny += y
                    }
                    x = nx
                    y = ny
                    subX = x
                    subY = y
                    path.moveTo(x, y)
                    ctrlOk = false
                    qOk = false
                }
                'L', 'l' -> {
                    var nx = num()
                    var ny = num()
                    if (rel) {
                        nx += x
                        ny += y
                    }
                    x = nx
                    y = ny
                    path.lineTo(x, y)
                    ctrlOk = false
                    qOk = false
                }
                'H', 'h' -> {
                    var nx = num()
                    if (rel) nx += x
                    x = nx
                    path.lineTo(x, y)
                    ctrlOk = false
                    qOk = false
                }
                'V', 'v' -> {
                    var ny = num()
                    if (rel) ny += y
                    y = ny
                    path.lineTo(x, y)
                    ctrlOk = false
                    qOk = false
                }
                'C', 'c' -> {
                    var a = num()
                    var b = num()
                    var c2 = num()
                    var d2 = num()
                    var e = num()
                    var f = num()
                    if (rel) {
                        a += x; b += y; c2 += x; d2 += y; e += x; f += y
                    }
                    path.cubicTo(a, b, c2, d2, e, f)
                    ctrlX = c2
                    ctrlY = d2
                    x = e
                    y = f
                    ctrlOk = true
                    qOk = false
                }
                'S', 's' -> {
                    var a = num()
                    var b = num()
                    var e = num()
                    var f = num()
                    if (rel) {
                        a += x; b += y; e += x; f += y
                    }
                    // 首控制点是上一条 C/S 第二控制点关于当前点的反射（否则即当前点）。
                    val r1x = if (ctrlOk) 2f * x - ctrlX else x
                    val r1y = if (ctrlOk) 2f * y - ctrlY else y
                    path.cubicTo(r1x, r1y, a, b, e, f)
                    ctrlX = a
                    ctrlY = b
                    x = e
                    y = f
                    ctrlOk = true
                    qOk = false
                }
                'Q', 'q' -> {
                    var a = num()
                    var b = num()
                    var e = num()
                    var f = num()
                    if (rel) {
                        a += x; b += y; e += x; f += y
                    }
                    // 二次贝塞尔升阶成三次，与三次共用控制点反射规则。
                    path.cubicTo(
                        x + 2f / 3f * (a - x), y + 2f / 3f * (b - y),
                        e + 2f / 3f * (a - e), f + 2f / 3f * (b - f),
                        e, f
                    )
                    qCtrlX = a
                    qCtrlY = b
                    x = e
                    y = f
                    ctrlOk = false
                    qOk = true
                }
                'T', 't' -> {
                    var e = num()
                    var f = num()
                    if (rel) {
                        e += x; f += y
                    }
                    // 首控制点是上一条 Q/T 控制点关于当前点的反射（否则即当前点）。
                    val r1x = if (qOk) 2f * x - qCtrlX else x
                    val r1y = if (qOk) 2f * y - qCtrlY else y
                    path.cubicTo(
                        x + 2f / 3f * (r1x - x), y + 2f / 3f * (r1y - y),
                        e + 2f / 3f * (r1x - e), f + 2f / 3f * (r1y - f),
                        e, f
                    )
                    qCtrlX = r1x
                    qCtrlY = r1y
                    x = e
                    y = f
                    ctrlOk = false
                    qOk = true
                }
                'Z', 'z' -> {
                    path.close()
                    x = subX
                    y = subY
                    ctrlOk = false
                    qOk = false
                    // Z 之后隐式命令是 L（大写 Z）/ l（小写 z）
                    prev = if (cmd == 'Z') 'L' else 'l'
                    continue
                }
                'A', 'a' -> throw IllegalArgumentException("arc is not supported")
                else -> throw IllegalArgumentException("bad path command: $cmd")
            }
            prev = cmd
        }
        return path
    }
}
