package com.phicdy.mycuration.curationlist

import android.content.Context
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
import com.phicdy.mycuration.resource.MyCurationTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CurationListFragment : Fragment() {

    private val viewModel: CurationListViewModel by viewModels()

    private var listener: OnCurationListFragmentListener? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        listener = context as? OnCurationListFragmentListener
            ?: throw ClassCastException("$context must implement OnCurationListFragmentListener")
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        ComposeView(requireContext()).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                MyCurationTheme {
                    val uiState by viewModel.uiState.collectAsState()
                    CurationListScreen(
                        uiState = uiState,
                        onCurationClick = { listener?.onCurationListClicked(it) },
                        onEditClick = { listener?.startEditCurationActivity(it) },
                        onDeleteClick = viewModel::delete,
                    )
                }
            }
        }

    override fun onResume() {
        super.onResume()
        viewModel.load()
    }

    override fun onDetach() {
        super.onDetach()
        listener = null
    }

    interface OnCurationListFragmentListener {
        fun onCurationListClicked(curationId: Int)
        fun startEditCurationActivity(editCurationId: Int)
    }
}
