package com.example.formula1

import android.os.Bundle
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.formula1.data.ServiceLocator
import com.example.formula1.viewmodel.RaceResultsViewModel
import com.example.formula1.viewmodel.ViewModelFactory

/** Rezultati jedne trke, od prvog do poslednjeg mesta. Runda i naziv trke stizu preko Intent-a. */
class ResultsActivity : AppCompatActivity() {

    private val round by lazy { intent.getIntExtra(EXTRA_RACE_NUMBER, 1) }

    private val viewModel: RaceResultsViewModel by viewModels {
        ViewModelFactory { RaceResultsViewModel(ServiceLocator.repository, round) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_results)
        applyInsets()

        findViewById<android.view.View>(R.id.btnBack).setOnClickListener { finish() }

        // Naslov: naziv trke ako je stigao, inace obican "Rezultati"
        intent.getStringExtra(EXTRA_RACE_NAME)?.takeIf { it.isNotBlank() }?.let {
            findViewById<TextView>(R.id.tvResultsTitle).text = it
        }

        val adapter = ResultsAdapter { item -> openDriver(item.driverId) }
        val list = findViewById<RecyclerView>(R.id.rvResults)
        list.layoutManager = LinearLayoutManager(this)
        list.addItemDecoration(ItemSpacing(resources.getDimensionPixelSize(R.dimen.spacing_sm)))
        list.adapter = adapter

        val error = findViewById<TextView>(R.id.tvError)
        error.setOnClickListener { viewModel.load() }

        viewModel.state.observe(this) { state ->
            renderListState(
                state = state,
                list = list,
                progress = findViewById(R.id.progress),
                empty = findViewById(R.id.tvEmpty),
                error = error
            ) { items -> adapter.setItems(items) }
        }
    }

    companion object {
        const val EXTRA_RACE_NUMBER = "race_number"
        const val EXTRA_RACE_NAME = "race_name"
    }
}
