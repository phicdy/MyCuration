package com.phicdy.mycuration.filterlist

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.phicdy.feature_register_filter.RegisterFilterActivity
import com.phicdy.mycuration.resource.MyCurationTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FilterListFragment : Fragment() {

    private val viewModel: FilterListViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MyCurationTheme {
                    val uiState by viewModel.uiState.collectAsState()
                    FilterListScreen(
                        uiState = uiState,
                        onEnabledChange = viewModel::setEnabled,
                        onEditClick = ::startEditActivity,
                        onDeleteClick = viewModel::delete,
                    )
                }
            }
        }

    override fun onResume() {
        super.onResume()
        viewModel.load()
    }

    private fun startEditActivity(filterId: Int) {
        val intent = Intent(requireContext(), RegisterFilterActivity::class.java)
        intent.putExtra(RegisterFilterActivity.KEY_EDIT_FILTER_ID, filterId)
        startActivity(intent)
    }
}
