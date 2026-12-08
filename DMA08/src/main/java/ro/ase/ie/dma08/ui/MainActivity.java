package ro.ase.ie.dma08.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.snackbar.Snackbar;

import ro.ase.ie.dma08.R;
import ro.ase.ie.dma08.data.TodoRepository;
import ro.ase.ie.dma08.databinding.ActivityMainBinding;

/**
 * Only draws the UiState exposed by the ViewModel: it never touches Firebase, Retrofit or Room.
 */
public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private TodoAdapter adapter;
    private TodoViewModel viewModel;
    private Snackbar offlineSnackbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        EdgeToEdge.enable(this);
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // RecyclerView needs a LayoutManager and an adapter
        adapter = new TodoAdapter();
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        binding.rvTodos.setLayoutManager(layoutManager);
        binding.rvTodos.addItemDecoration(
                new DividerItemDecoration(this, layoutManager.getOrientation()));
        binding.rvTodos.setAdapter(adapter);

        // The ViewModel is kept by the system across rotations
        viewModel = new ViewModelProvider(this).get(TodoViewModel.class);

        binding.btnRetry.setOnClickListener(v -> viewModel.loadTodos());
        viewModel.getState().observe(this, this::render);   // render() runs on every new state

        // A tick on a checkbox goes to the ViewModel
        adapter.setOnCompletedChangedListener(viewModel::setCompleted);
        viewModel.getMessage().observe(this, messageRes -> {
            if (messageRes != null) {
                Toast.makeText(this, messageRes, Toast.LENGTH_LONG).show();
                viewModel.messageShown();
            }
        });
    }

    private void render(UiState state) {
        if (offlineSnackbar != null) {
            offlineSnackbar.dismiss();
        }
        binding.progressBar.setVisibility(state.status == UiState.Status.LOADING ? View.VISIBLE : View.GONE);
        binding.rvTodos.setVisibility(state.status == UiState.Status.SUCCESS ? View.VISIBLE : View.GONE);
        binding.tvSource.setVisibility(state.status == UiState.Status.SUCCESS ? View.VISIBLE : View.GONE);
        binding.errorGroup.setVisibility(state.status == UiState.Status.ERROR ? View.VISIBLE : View.GONE);

        switch (state.status) {
            case SUCCESS:
                adapter.submitList(state.todos);
                binding.tvSource.setText(sourceText(state.source));
                if (state.source == TodoRepository.Source.ROOM) {
                    showOfflineMessage();
                }
                break;
            case ERROR:
                binding.tvError.setText(getString(state.messageRes, state.messageArgs));
                break;
            case LOADING:
            default:
                break;
        }
    }

    private int sourceText(TodoRepository.Source source) {
        switch (source) {
            case FIREBASE:
                return R.string.source_firebase;
            case NETWORK:
                return R.string.source_network;
            case ROOM:
            default:
                return R.string.source_room;
        }
    }

    /** The list on screen came from the database: say so and offer to try again. */
    private void showOfflineMessage() {
        offlineSnackbar = Snackbar.make(binding.getRoot(), R.string.showing_saved_todos,
                        Snackbar.LENGTH_INDEFINITE)
                .setAction(R.string.retry, v -> viewModel.loadTodos());
        offlineSnackbar.show();
    }
}
