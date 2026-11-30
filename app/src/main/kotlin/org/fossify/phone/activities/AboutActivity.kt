package org.fossify.phone.activities

import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.Intent.ACTION_SEND
import android.content.Intent.ACTION_SENDTO
import android.content.Intent.EXTRA_EMAIL
import android.content.Intent.EXTRA_SUBJECT
import android.content.Intent.EXTRA_TEXT
import android.content.Intent.createChooser
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.core.net.toUri
import org.fossify.commons.activities.ContributorsActivity
import org.fossify.commons.activities.FAQActivity
import org.fossify.commons.activities.LicenseActivity
import org.fossify.commons.dialogs.ConfirmationAdvancedDialog
import org.fossify.commons.extensions.baseConfig
import org.fossify.commons.extensions.beVisibleIf
import org.fossify.commons.extensions.getProperPrimaryColor
import org.fossify.commons.extensions.launchViewIntent
import org.fossify.commons.extensions.showErrorToast
import org.fossify.commons.extensions.toast
import org.fossify.commons.extensions.updateTextColors
import org.fossify.commons.extensions.viewBinding
import org.fossify.commons.helpers.APP_FAQ
import org.fossify.commons.helpers.APP_ICON_IDS
import org.fossify.commons.helpers.APP_LAUNCHER_NAME
import org.fossify.commons.helpers.APP_LICENSES
import org.fossify.commons.helpers.APP_NAME
import org.fossify.commons.helpers.APP_PACKAGE_NAME
import org.fossify.commons.helpers.APP_VERSION_NAME
import org.fossify.commons.helpers.NavigationIcon
import org.fossify.commons.helpers.SHOW_FAQ_BEFORE_MAIL
import org.fossify.commons.models.FAQItem
import org.fossify.phone.BuildConfig
import org.fossify.phone.R
import org.fossify.phone.databinding.ActivityAboutBinding

class AboutActivity : SimpleActivity() {
    companion object {
        private const val DEVELOPER_EMAIL = "walusimbileon2@gmail.com"
        private const val DONATE_SGSS_URL = "https://donate-to-sgss.pages.dev/"
        private const val DEVELOPER_GITHUB_URL = "https://github.com/Walusimbi-Leon"
        private const val EASTER_EGG_TIME_LIMIT = 3000L
        private const val EASTER_EGG_REQUIRED_CLICKS = 7
    }

    private val binding by viewBinding(ActivityAboutBinding::inflate)
    private var firstVersionClickTS = 0L
    private var clicksSinceFirstClick = 0

    private val appName get() = intent.getStringExtra(APP_NAME) ?: getString(R.string.app_name)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        binding.apply {
            setupEdgeToEdge(padBottomSystem = listOf(aboutNestedScrollview))
            setupMaterialScrollListener(aboutNestedScrollview, aboutAppbar)
        }
    }

    override fun onResume() {
        super.onResume()
        setupTopAppBar(binding.aboutAppbar, NavigationIcon.Arrow)

        @Suppress("UNCHECKED_CAST")
        val faqItems = intent.getSerializableExtra(APP_FAQ) as? ArrayList<FAQItem> ?: arrayListOf()
        val versionName = intent.getStringExtra(APP_VERSION_NAME) ?: BuildConfig.VERSION_NAME
        val pkgName = intent.getStringExtra(APP_PACKAGE_NAME) ?: packageName

        binding.apply {
            aboutFaqHolder.beVisibleIf(faqItems.isNotEmpty())
            aboutFaqHolder.setOnClickListener { launchFAQActivity(faqItems) }

            aboutKnownIssuesHolder.setOnClickListener {
                launchViewIntent("$DEVELOPER_GITHUB_URL")
            }

            aboutEmailHolder.setOnClickListener { onEmailClick() }
            aboutInviteHolder.setOnClickListener { onInviteClick() }
            aboutContributorsHolder.setOnClickListener {
                startActivity(Intent(applicationContext, ContributorsActivity::class.java))
            }
            aboutDonateHolder.setOnClickListener {
                launchViewIntent(DONATE_SGSS_URL)
            }
            aboutGithubHolder.setOnClickListener {
                launchViewIntent(DEVELOPER_GITHUB_URL)
            }
            aboutLicenseHolder.setOnClickListener { onLicenseClick() }

            aboutVersionLabel.text = getString(org.fossify.commons.R.string.version_placeholder, versionName)
            aboutPackageName.text = pkgName
            aboutVersionHolder.setOnClickListener { onVersionClick() }

            updateTextColors(aboutHolder)
            arrayOf(
                aboutSupportLabel,
                aboutHelpUsLabel,
                aboutSocialLabel,
                aboutOtherLabel
            ).forEach {
                it.setTextColor(getProperPrimaryColor())
            }
        }
    }

    private fun onEmailClick() {
        if (intent.getBooleanExtra(SHOW_FAQ_BEFORE_MAIL, false) && !baseConfig.wasBeforeAskingShown) {
            baseConfig.wasBeforeAskingShown = true
            val message = "${getString(org.fossify.commons.R.string.before_asking_question_read_faq)}\n\n${getString(org.fossify.commons.R.string.make_sure_latest)}"
            ConfirmationAdvancedDialog(
                this,
                message = message,
                messageId = null,
                positive = org.fossify.commons.R.string.read_faq,
                negative = org.fossify.commons.R.string.skip
            ) { success ->
                if (success) {
                    @Suppress("UNCHECKED_CAST")
                    val faqItems = intent.getSerializableExtra(APP_FAQ) as? ArrayList<FAQItem> ?: arrayListOf()
                    launchFAQActivity(faqItems)
                } else {
                    launchEmailIntent()
                }
            }
        } else {
            launchEmailIntent()
        }
    }

    private fun launchFAQActivity(faqItems: ArrayList<FAQItem>) {
        Intent(applicationContext, FAQActivity::class.java).apply {
            putExtra(APP_ICON_IDS, intent.getIntegerArrayListExtra(APP_ICON_IDS) ?: getAppIconIDs())
            putExtra(APP_LAUNCHER_NAME, intent.getStringExtra(APP_LAUNCHER_NAME) ?: getAppLauncherName())
            putExtra(APP_FAQ, faqItems)
            startActivity(this)
        }
    }

    private fun launchEmailIntent() {
        val versionName = intent.getStringExtra(APP_VERSION_NAME) ?: BuildConfig.VERSION_NAME
        val appVersion = getString(org.fossify.commons.R.string.app_version, versionName)
        val deviceOS = getString(org.fossify.commons.R.string.device_os, Build.VERSION.RELEASE)
        val body = "$appVersion\n$deviceOS\n------------------------------\n\n"
        val selectorIntent = Intent(ACTION_SENDTO).setData("mailto:$DEVELOPER_EMAIL".toUri())
        val emailIntent = Intent(ACTION_SEND).apply {
            putExtra(EXTRA_EMAIL, arrayOf(DEVELOPER_EMAIL))
            putExtra(EXTRA_SUBJECT, appName)
            putExtra(EXTRA_TEXT, body)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            selector = selectorIntent
        }
        try {
            startActivity(emailIntent)
        } catch (e: ActivityNotFoundException) {
            val chooser = createChooser(emailIntent, getString(org.fossify.commons.R.string.send_email))
            try {
                startActivity(chooser)
            } catch (e: Exception) {
                toast(org.fossify.commons.R.string.no_email_client_found)
            }
        } catch (e: Exception) {
            showErrorToast(e)
        }
    }

    private fun onInviteClick() {
        val text = String.format(getString(org.fossify.commons.R.string.share_text), appName, DEVELOPER_GITHUB_URL)
        Intent().apply {
            action = ACTION_SEND
            putExtra(EXTRA_SUBJECT, appName)
            putExtra(EXTRA_TEXT, text)
            type = "text/plain"
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(createChooser(this, getString(org.fossify.commons.R.string.invite_via)))
        }
    }

    private fun onLicenseClick() {
        Intent(applicationContext, LicenseActivity::class.java).apply {
            putExtra(APP_ICON_IDS, intent.getIntegerArrayListExtra(APP_ICON_IDS) ?: getAppIconIDs())
            putExtra(APP_LAUNCHER_NAME, intent.getStringExtra(APP_LAUNCHER_NAME) ?: getAppLauncherName())
            putExtra(APP_LICENSES, intent.getLongExtra(APP_LICENSES, 0))
            startActivity(this)
        }
    }

    private fun onVersionClick() {
        if (firstVersionClickTS == 0L) {
            firstVersionClickTS = System.currentTimeMillis()
            Handler(Looper.getMainLooper()).postDelayed({
                firstVersionClickTS = 0L
                clicksSinceFirstClick = 0
            }, EASTER_EGG_TIME_LIMIT)
        }
        clicksSinceFirstClick++
        if (clicksSinceFirstClick >= EASTER_EGG_REQUIRED_CLICKS) {
            toast(org.fossify.commons.R.string.hello)
            firstVersionClickTS = 0L
            clicksSinceFirstClick = 0
        }
    }
}
