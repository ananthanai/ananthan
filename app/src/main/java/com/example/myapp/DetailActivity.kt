package com.example.myapp

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.myapp.databinding.ActivityDetailBinding

class DetailActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_COUNT = "extra_count"
    }

    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val count = intent.getIntExtra(EXTRA_COUNT, 0)
        binding.textViewDetailCount.text = getString(R.string.detail_count_label, count)
        binding.textViewDetailMessage.text = getDetailMessage(count)
    }

    private fun getDetailMessage(count: Int): String {
        return when {
            count == 0 -> getString(R.string.detail_message_zero)
            count < 10 -> getString(R.string.detail_message_low, count)
            count < 50 -> getString(R.string.detail_message_medium, count)
            else -> getString(R.string.detail_message_high, count)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}
