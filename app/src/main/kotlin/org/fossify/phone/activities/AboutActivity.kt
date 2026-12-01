package org.fossify.phone.activities

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import org.fossify.commons.extensions.getProperPrimaryColor
import org.fossify.commons.extensions.launchViewIntent
import org.fossify.commons.extensions.toast
import org.fossify.commons.extensions.updateTextColors
import org.fossify.commons.extensions.viewBinding
import org.fossify.commons.helpers.NavigationIcon
import org.fossify.phone.BuildConfig
import org.fossify.phone.R
import org.fossify.phone.databinding.ActivityAboutBinding

class AboutActivity : SimpleActivity() {
    private val binding by viewBinding(ActivityAboutBinding::inflate)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        binding.apply {
            setupEdgeToEdge(padBottomSystem = listOf(aboutNestedScrollview))
            setupMaterialScrollListener(aboutNestedScrollview, aboutAppbar)
            aboutVersionLabel.text = "${getString(R.string.app_name)} · v${BuildConfig.VERSION_NAME}"
        }

        setupSupport()
        setupHelpUs()
        setupSocials()
    }

    override fun onResume() {
        super.onResume()
        setupTopAppBar(binding.aboutAppbar, NavigationIcon.Arrow)
        updateTextColors(binding.aboutHolder)

        val primaryColor = getProperPrimaryColor()
        arrayOf(
            binding.aboutSupportSectionLabel,
            binding.aboutHelpUsSectionLabel,
            binding.aboutSocialsSectionLabel
        ).forEach {
            it.setTextColor(primaryColor)
        }
    }

    private fun setupSupport() {
        binding.aboutEmailHolder.setOnClickListener {
            val email = getString(R.string.my_email)
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$email")
                putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name))
            }
            try {
                startActivity(intent)
            } catch (_: Exception) {
                toast(email)
            }
        }
    }

    private fun setupHelpUs() {
        binding.aboutDonateHolder.setOnClickListener {
            launchViewIntent(getString(R.string.donate_url))
        }
    }

    private fun setupSocials() {
        binding.aboutGithubHolder.setOnClickListener {
            launchViewIntent(getString(R.string.github_url))
        }
    }
}
