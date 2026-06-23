package {{PACKAGE_NAME}}

import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2

class IntroActivity : AppCompatActivity() {

    private data class Slide(val asset: String, val title: String, val desc: String)

    private val slides = listOf<Slide>(
{{INTRO_SLIDES_DATA}}
    )

    private lateinit var pager: ViewPager2
    private var dotViews: Array<View> = emptyArray()
    private lateinit var actionBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        if (prefs.getBoolean("intro_shown", false) || slides.isEmpty()) {
            goMain(); return
        }
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        )
        buildUi()
    }

    private fun buildUi() {
        val root = FrameLayout(this)
        root.setBackgroundColor(Color.BLACK)

        // ViewPager2 fills the whole screen
        pager = ViewPager2(this)
        pager.adapter = SlidesAdapter()
        root.addView(pager, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        ))

        // Bottom bar: dots + action button
        val bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            val hPad = dp(24)
            val bPad = dp(48)
            setPadding(hPad, 0, hPad, bPad)
        }

        val dotsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        dotViews = Array(slides.size) { i ->
            View(this).apply {
                val sz = dp(8)
                val lp = LinearLayout.LayoutParams(sz, sz).also {
                    it.marginStart = dp(4); it.marginEnd = dp(4)
                }
                layoutParams = lp
                val d = GradientDrawable()
                d.shape = GradientDrawable.OVAL
                d.setColor(if (i == 0) Color.WHITE else Color.argb(100, 255, 255, 255))
                background = d
            }
        }
        dotViews.forEach { dotsRow.addView(it) }
        bottomBar.addView(dotsRow)

        val spacer = Space(this)
        spacer.layoutParams = LinearLayout.LayoutParams(1, dp(20))
        bottomBar.addView(spacer)

        actionBtn = Button(this).apply {
            text = if (slides.size == 1) "Get Started" else "Next"
            setTextColor(Color.parseColor("#1F1F3A"))
            setBackgroundColor(Color.WHITE)
            textSize = 16f
            isAllCaps = false
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52)
            )
            setOnClickListener { onAction() }
        }
        bottomBar.addView(actionBtn)

        val bottomLp = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM
        )
        root.addView(bottomBar, bottomLp)

        // Skip button (conditional)
{{INTRO_SKIP_BUTTON_CODE}}

        pager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(pos: Int) { syncUi(pos) }
        })

        setContentView(root)
    }

    private fun syncUi(pos: Int) {
        dotViews.forEachIndexed { i, v ->
            val d = v.background as GradientDrawable
            d.setColor(if (i == pos) Color.WHITE else Color.argb(100, 255, 255, 255))
        }
        actionBtn.text = if (pos == slides.size - 1) "Get Started" else "Next"
    }

    private fun onAction() {
        val cur = pager.currentItem
        if (cur < slides.size - 1) {
            pager.currentItem = cur + 1
        } else {
            markShown(); goMain()
        }
    }

    private fun markShown() {
        getSharedPreferences("app_prefs", MODE_PRIVATE).edit()
            .putBoolean("intro_shown", true).apply()
    }

    private fun goMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    @Deprecated("Deprecated in API 33")
    override fun onBackPressed() { /* disabled during intro */ }

    // ── ViewPager2 adapter ──────────────────────────────────────────────────────

    inner class SlidesAdapter : RecyclerView.Adapter<SlidesAdapter.VH>() {

        inner class VH(val root: FrameLayout) : RecyclerView.ViewHolder(root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
            val frame = FrameLayout(parent.context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setBackgroundColor(Color.BLACK)
            }

            val imgView = ImageView(parent.context).apply {
                scaleType = ImageView.ScaleType.CENTER_CROP
                tag = "img"
            }
            frame.addView(imgView, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            ))

            // Gradient overlay at bottom
            val grad = View(parent.context).apply {
                background = GradientDrawable(
                    GradientDrawable.Orientation.BOTTOM_TOP,
                    intArrayOf(Color.argb(210, 0, 0, 0), Color.TRANSPARENT)
                )
            }
            frame.addView(grad, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                dp(320),
                Gravity.BOTTOM
            ))

            // Text block
            val block = LinearLayout(parent.context).apply {
                orientation = LinearLayout.VERTICAL
                val hPad = dp(24)
                val bPad = dp(180)
                setPadding(hPad, 0, hPad, bPad)
                gravity = Gravity.BOTTOM or Gravity.START
            }
            val titleTv = TextView(parent.context).apply {
                tag = "title"
                setTextColor(Color.WHITE)
                textSize = 26f
                typeface = android.graphics.Typeface.DEFAULT_BOLD
            }
            val descTv = TextView(parent.context).apply {
                tag = "desc"
                setTextColor(Color.argb(200, 255, 255, 255))
                textSize = 15f
                setPadding(0, dp(8), 0, 0)
            }
            block.addView(titleTv)
            block.addView(descTv)
            frame.addView(block, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
                Gravity.BOTTOM
            ))

            return VH(frame)
        }

        override fun onBindViewHolder(holder: VH, position: Int) {
            val slide = slides[position]
            val img   = holder.root.findViewWithTag<ImageView>("img")
            val title = holder.root.findViewWithTag<TextView>("title")
            val desc  = holder.root.findViewWithTag<TextView>("desc")
            try {
                assets.open("intro_slides/${slide.asset}").use { s ->
                    img.setImageBitmap(BitmapFactory.decodeStream(s))
                }
            } catch (e: Exception) {
                img.setBackgroundColor(Color.DKGRAY)
            }
            title.text = slide.title
            title.visibility = if (slide.title.isBlank()) View.GONE else View.VISIBLE
            desc.text = slide.desc
            desc.visibility = if (slide.desc.isBlank()) View.GONE else View.VISIBLE
        }

        override fun getItemCount() = slides.size
    }
}
