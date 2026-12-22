package com.qafost.asmaany.ui.design

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * أيقونات «أسمعني» — مرسومة للتطبيق، مش من مكتبة.
 *
 * كلها شبكة 24×24، سماكة خط 1.75، نهايات وزوايا مدوّرة، ومستوحاة من
 * الموسيقى: فينيل، موجة صوت، بث. التلوين بيجي من الـIcon tint عادي.
 */
object EdIcons {

    private fun build(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply(block).build()

    private fun ImageVector.Builder.stroke(pathBuilder: PathBuilder.() -> Unit) {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.75f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = pathBuilder,
        )
    }

    private fun ImageVector.Builder.fill(pathBuilder: PathBuilder.() -> Unit) {
        path(
            fill = SolidColor(Color.Black),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.6f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = pathBuilder,
        )
    }

    private fun PathBuilder.circle(cx: Float, cy: Float, r: Float) {
        moveTo(cx, cy - r)
        arcToRelative(r, r, 0f, true, true, 0f, r * 2f)
        arcToRelative(r, r, 0f, true, true, 0f, -r * 2f)
        close()
    }

    /** فينيل: دايرة كبيرة + المركز + خرم المحور. */
    val Vinyl: ImageVector = build("vinyl") {
        stroke { circle(12f, 12f, 8.2f) }
        stroke { circle(12f, 12f, 2.3f) }
        stroke {
            moveTo(12f, 3.8f)
            lineTo(12f, 1.9f)
        }
    }

    /** موجة صوت — المكتبة. */
    val Wave: ImageVector = build("wave") {
        stroke {
            moveTo(5f, 9.5f); lineTo(5f, 14.5f)
            moveTo(9f, 6f); lineTo(9f, 18f)
            moveTo(13f, 8f); lineTo(13f, 16f)
            moveTo(17f, 5.5f); lineTo(17f, 18.5f)
            moveTo(20.5f, 10f); lineTo(20.5f, 14f)
        }
    }

    val Lens: ImageVector = build("lens") {
        stroke { circle(10.8f, 10.8f, 6.6f) }
        stroke {
            moveTo(15.6f, 15.6f)
            lineTo(20f, 20f)
        }
    }

    /** بث الراديو: نقطة + موجات. */
    val Broadcast: ImageVector = build("broadcast") {
        stroke { circle(12f, 12f, 2.2f) }
        stroke {
            moveTo(7.6f, 7.6f)
            quadTo(5.2f, 12f, 7.6f, 16.4f)
        }
        stroke {
            moveTo(16.4f, 7.6f)
            quadTo(18.8f, 12f, 16.4f, 16.4f)
        }
        stroke {
            moveTo(4.8f, 4.8f)
            quadTo(1.2f, 12f, 4.8f, 19.2f)
        }
        stroke {
            moveTo(19.2f, 4.8f)
            quadTo(22.8f, 12f, 19.2f, 19.2f)
        }
    }

    val Play: ImageVector = build("play") {
        fill {
            moveTo(9f, 6.6f)
            lineTo(18.2f, 12f)
            lineTo(9f, 17.4f)
            close()
        }
    }

    val Pause: ImageVector = build("pause") {
        fill {
            moveTo(8.6f, 6f); lineTo(11.2f, 6f); lineTo(11.2f, 18f); lineTo(8.6f, 18f); close()
            moveTo(13.4f, 6f); lineTo(16f, 6f); lineTo(16f, 18f); lineTo(13.4f, 18f); close()
        }
    }

    val Next: ImageVector = build("next") {
        fill {
            moveTo(7.5f, 6.6f)
            lineTo(15.4f, 12f)
            lineTo(7.5f, 17.4f)
            close()
        }
        stroke {
            moveTo(18f, 6.5f)
            lineTo(18f, 17.5f)
        }
    }

    val Previous: ImageVector = build("previous") {
        fill {
            moveTo(16.5f, 6.6f)
            lineTo(8.6f, 12f)
            lineTo(16.5f, 17.4f)
            close()
        }
        stroke {
            moveTo(6f, 6.5f)
            lineTo(6f, 17.5f)
        }
    }

    val ChevronDown: ImageVector = build("chevron_down") {
        stroke {
            moveTo(6.5f, 9.5f)
            lineTo(12f, 15f)
            lineTo(17.5f, 9.5f)
        }
    }

    val ChevronUp: ImageVector = build("chevron_up") {
        stroke {
            moveTo(6.5f, 14.5f)
            lineTo(12f, 9f)
            lineTo(17.5f, 14.5f)
        }
    }

    val Heart: ImageVector = build("heart") {
        stroke {
            moveTo(12f, 19.6f)
            curveTo(9.4f, 17.8f, 5.2f, 14.6f, 5.2f, 10.6f)
            curveTo(5.2f, 8.3f, 7f, 6.6f, 9.1f, 6.6f)
            curveTo(10.5f, 6.6f, 11.5f, 7.4f, 12f, 8.3f)
            curveTo(12.5f, 7.4f, 13.5f, 6.6f, 14.9f, 6.6f)
            curveTo(17f, 6.6f, 18.8f, 8.3f, 18.8f, 10.6f)
            curveTo(18.8f, 14.6f, 14.6f, 17.8f, 12f, 19.6f)
            close()
        }
    }

    val Shuffle: ImageVector = build("shuffle") {
        stroke {
            moveTo(4f, 7.5f); lineTo(7.2f, 7.5f); lineTo(16.8f, 16.5f); lineTo(20f, 16.5f)
            moveTo(4f, 16.5f); lineTo(7.2f, 16.5f); lineTo(16.8f, 7.5f); lineTo(20f, 7.5f)
            moveTo(17.6f, 4.5f); lineTo(20f, 7.5f); lineTo(17.6f, 10.5f)
            moveTo(17.6f, 13.5f); lineTo(20f, 16.5f); lineTo(17.6f, 19.5f)
        }
    }

    val Repeat: ImageVector = build("repeat") {
        stroke {
            moveTo(6f, 8.5f); lineTo(15.5f, 8.5f)
            moveTo(13.5f, 6.5f); lineTo(15.5f, 8.5f); lineTo(13.5f, 10.5f)
            moveTo(18f, 15.5f); lineTo(8.5f, 15.5f)
            moveTo(10.5f, 13.5f); lineTo(8.5f, 15.5f); lineTo(10.5f, 17.5f)
        }
    }

    val Sliders: ImageVector = build("sliders") {
        stroke {
            moveTo(4f, 7.5f); lineTo(20f, 7.5f)
            moveTo(4f, 16.5f); lineTo(20f, 16.5f)
        }
        stroke { circle(9.5f, 7.5f, 2.2f) }
        stroke { circle(15f, 16.5f, 2.2f) }
    }

    val Close: ImageVector = build("close") {
        stroke {
            moveTo(6.5f, 6.5f); lineTo(17.5f, 17.5f)
            moveTo(17.5f, 6.5f); lineTo(6.5f, 17.5f)
        }
    }

    val Plus: ImageVector = build("plus") {
        stroke {
            moveTo(12f, 5f); lineTo(12f, 19f)
            moveTo(5f, 12f); lineTo(19f, 12f)
        }
    }

    val Trash: ImageVector = build("trash") {
        stroke {
            moveTo(4.5f, 7f); lineTo(19.5f, 7f)
            moveTo(9.5f, 7f); lineTo(9.5f, 4.8f); lineTo(14.5f, 4.8f); lineTo(14.5f, 7f)
            moveTo(6.5f, 7f); lineTo(7.4f, 19.2f); lineTo(16.6f, 19.2f); lineTo(17.5f, 7f)
            moveTo(10.5f, 10.5f); lineTo(10.5f, 15.8f)
            moveTo(13.5f, 10.5f); lineTo(13.5f, 15.8f)
        }
    }

    val Clock: ImageVector = build("clock") {
        stroke { circle(12f, 12f, 8.2f) }
        stroke {
            moveTo(12f, 7.6f); lineTo(12f, 12.4f); lineTo(15.4f, 14.4f)
        }
    }

    /** سهم رجوع — بيتقلب مع اتجاه الصفحة. */
    val Arrow: ImageVector = build("arrow") {
        stroke {
            moveTo(5f, 12f)
            lineTo(19f, 12f)
        }
        stroke {
            moveTo(12.5f, 5.5f)
            lineTo(19f, 12f)
            lineTo(12.5f, 18.5f)
        }
    }

    /** فقاعة كلام — زرار الكلمات. */
    val Lyrics: ImageVector = build("lyrics") {
        stroke {
            moveTo(4.5f, 6.2f)
            lineTo(19.5f, 6.2f)
            lineTo(19.5f, 15.4f)
            lineTo(11f, 15.4f)
            lineTo(6.4f, 18.8f)
            lineTo(6.4f, 15.4f)
            lineTo(4.5f, 15.4f)
            close()
        }
        stroke {
            moveTo(8.4f, 9.6f)
            lineTo(15.6f, 9.6f)
        }
        stroke {
            moveTo(8.4f, 12.6f)
            lineTo(13f, 12.6f)
        }
    }

    val Moon: ImageVector = build("moon") {
        stroke {
            moveTo(19f, 15.2f)
            curveTo(17.6f, 16.1f, 15.9f, 16.6f, 14.1f, 16.6f)
            curveTo(9.6f, 16.6f, 6f, 13f, 6f, 8.5f)
            curveTo(6f, 7.3f, 6.2f, 6.2f, 6.7f, 5.2f)
            curveTo(4.5f, 6.7f, 3.2f, 9.2f, 3.2f, 12f)
            curveTo(3.2f, 16.4f, 6.8f, 20f, 11.2f, 20f)
            curveTo(14.3f, 20f, 17.1f, 18.2f, 18.4f, 15.6f)
            close()
        }
    }

    val Download: ImageVector = build("download") {
        stroke {
            moveTo(12f, 4.5f); lineTo(12f, 15f)
            moveTo(7.8f, 11f); lineTo(12f, 15.2f); lineTo(16.2f, 11f)
            moveTo(5f, 19f); lineTo(19f, 19f)
        }
    }
}
