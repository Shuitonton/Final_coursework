package com.example.redbooklite

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.fragment.app.Fragment
import com.example.redbooklite.ui.auth.LoginActivity
import com.example.redbooklite.ui.feed.FeedFragment
import com.example.redbooklite.ui.market.MarketFragment
import com.example.redbooklite.ui.profile.ProfileFragment
import com.example.redbooklite.ui.publish.PublishActivity
import com.example.redbooklite.ui.search.SearchActivity
import com.example.redbooklite.util.TokenManager

class MainActivity : AppCompatActivity() {

    private lateinit var tvPageTitle: TextView
    private lateinit var tvTabHome: TextView
    private lateinit var tvTabMarket: TextView
    private lateinit var tvTabMessage: TextView
    private lateinit var tvTabMe: TextView

    private val feedFragment = FeedFragment()
    private val marketFragment = MarketFragment()
    private val profileFragment = ProfileFragment()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 未登录跳回登录页
        if (!TokenManager.isLoggedIn) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        WindowCompat.setDecorFitsSystemWindows(window, true)
        setContentView(R.layout.activity_main)

        findViewById<android.view.View>(R.id.bottomNav)?.apply {
            elevation = 0f; translationZ = 0f
        }

        tvPageTitle = findViewById(R.id.tvPageTitle)
        tvTabHome = findViewById(R.id.tvTabHome)
        tvTabMarket = findViewById(R.id.tvTabMarket)
        tvTabMessage = findViewById(R.id.tvTabMessage)
        tvTabMe = findViewById(R.id.tvTabMe)

        tvTabHome.setOnClickListener {
            showFragment(feedFragment, getString(R.string.feed_title)); updateTabStyle(Tab.HOME)
        }
        tvTabMarket.setOnClickListener {
            showFragment(marketFragment, getString(R.string.market_title)); updateTabStyle(Tab.MARKET)
        }
        findViewById<android.view.View>(R.id.tabPublish).setOnClickListener {
            startActivity(Intent(this, PublishActivity::class.java))
        }
        findViewById<android.view.View>(R.id.tabMessage).setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }
        tvTabMe.setOnClickListener {
            showFragment(profileFragment, getString(R.string.profile_title)); updateTabStyle(Tab.ME)
        }

        if (savedInstanceState == null) {
            showFragment(feedFragment, getString(R.string.feed_title))
            updateTabStyle(Tab.HOME)
        }
    }

    private fun showFragment(fragment: Fragment, title: String) {
        tvPageTitle.text = title
        supportFragmentManager.beginTransaction().replace(R.id.fragmentContainer, fragment).commit()
    }

    private enum class Tab { HOME, MARKET, ME }

    private fun updateTabStyle(selected: Tab) {
        val activeColor = ContextCompat.getColor(this, R.color.text_primary)
        val inactiveColor = ContextCompat.getColor(this, R.color.nav_inactive)
        setTabTextStyle(tvTabHome, selected == Tab.HOME, activeColor, inactiveColor)
        setTabTextStyle(tvTabMarket, selected == Tab.MARKET, activeColor, inactiveColor)
        setTabTextStyle(tvTabMessage, false, activeColor, inactiveColor)
        setTabTextStyle(tvTabMe, selected == Tab.ME, activeColor, inactiveColor)
    }

    private fun setTabTextStyle(tv: TextView, selected: Boolean, active: Int, inactive: Int) {
        tv.setTextColor(if (selected) active else inactive)
        tv.setTypeface(null, if (selected) Typeface.BOLD else Typeface.NORMAL)
    }
}
