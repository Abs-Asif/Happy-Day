package Abdullah.and.monalisa

import android.content.Context
import android.util.AttributeSet
import android.view.MotionEvent
import android.widget.ScrollView

class LockableScrollView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ScrollView(context, attrs, defStyleAttr) {

    var isScrollable = false

    override fun onTouchEvent(ev: MotionEvent): Boolean {
        return if (isScrollable) {
            super.onTouchEvent(ev)
        } else {
            // Do not handle touch/drag for scrolling, but don't block clicks to children
            false
        }
    }

    override fun onInterceptTouchEvent(ev: MotionEvent): Boolean {
        return if (isScrollable) {
            super.onInterceptTouchEvent(ev)
        } else {
            // Let touch events pass through to child views (so cards can be clicked)
            false
        }
    }
}
