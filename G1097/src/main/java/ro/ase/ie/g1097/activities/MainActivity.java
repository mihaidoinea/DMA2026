package ro.ase.ie.g1097.activities;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.List;

import ro.ase.ie.g1097.adapter.MovieAdapter;
import ro.ase.ie.g1097.model.Movie;
import ro.ase.ie.g1097.R;
import ro.ase.ie.g1097.network.NetworkService;
import ro.ase.ie.g1097.viewmodel.MovieViewModel;
import ro.ase.ie.g1097.viewmodel.UiState;

public class MainActivity extends AppCompatActivity implements MovieAdapter.OnMovieListener {

    protected static final String POSITION_EXTRA = "position";
    protected static final String MOVIE_EXTRA = "movie";
    private FloatingActionButton fabInsert;
    private RecyclerView recyclerView;
    private ActivityResultLauncher<Intent> launcher;
    //    private ArrayAdapter<Movie> movieAdapter;
    private MovieAdapter movieAdapter;
    private MovieViewModel viewModel;   // holds the list and the state; survives rotation
    private Snackbar errorSnackbar;
    private MaterialToolbar toolbar;
    private TextView tvEmpty;

    private SwipeRefreshLayout swipeRefresher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // The adapter starts empty: the list comes from the ViewModel (see render())
        movieAdapter = new MovieAdapter(new ArrayList<>(), this);
        viewModel = new ViewModelProvider(this).get(MovieViewModel.class);

//        movieAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, movies);
        initControls();
        initListeners();

        launcher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult o) {
                        if(o.getResultCode() == RESULT_OK)
                        {
                            Intent intent = o.getData();
                            Movie movie = (Movie) intent.getSerializableExtra(MOVIE_EXTRA);
                            int position = intent.getIntExtra(POSITION_EXTRA, -1);
                            if(position == -1)
                                viewModel.addMovie(movie);
                            else
                                viewModel.updateMovie(position, movie);
                        }
                        else
                            Toast.makeText(MainActivity.this, "Action was cancelled by the user!", Toast.LENGTH_SHORT).show();
                    }
                });

        setupSwipeToDelete();
        viewModel.getState().observe(this, this::render);   // render() runs on every new state
    }

    /** Draws a UiState. The only place where the screen is updated. */
    private void render(UiState state) {
        movieAdapter.submitMovies(state.movies);
        swipeRefresher.setRefreshing(state.loading);

        // Both values are computed from the list in the state: no counter to keep in sync
        int count = state.movies.size();
        toolbar.setTitle(getString(R.string.title_with_count, count));
        tvEmpty.setVisibility(count == 0 ? View.VISIBLE : View.GONE);

        if (state.error == null) {
            if (errorSnackbar != null) {
                errorSnackbar.dismiss();
                errorSnackbar = null;
            }
        } else if (errorSnackbar == null || !errorSnackbar.isShown()) {
            errorSnackbar = Snackbar.make(recyclerView, state.error, Snackbar.LENGTH_INDEFINITE)
                    .setAction("Retry", v -> viewModel.loadRemoteMovies());
            errorSnackbar.show();
        }

        if (state.message != null) {
            Toast.makeText(this, state.message, Toast.LENGTH_SHORT).show();
            viewModel.messageShown();   // so it is not shown again after a rotation
        }
    }

    private void initListeners() {
        fabInsert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(MainActivity.this, ItemActivity.class);
                launcher.launch(intent);
            }
        });
        swipeRefresher.setOnRefreshListener(()->{
            viewModel.loadRemoteMovies();
        });
       /* listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

            }
        });*/
    }

    private void initControls() {
        fabInsert = findViewById(R.id.floatingActionButton);
        recyclerView = findViewById(R.id.rvMovies);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(movieAdapter);
        swipeRefresher=findViewById(R.id.swipeRefresher);
        toolbar = findViewById(R.id.topAppBar);
        tvEmpty = findViewById(R.id.tvEmpty);
    }

    @Override
    public void onMovieClick(Movie movie, int position) {
        Intent intent = new Intent(MainActivity.this, ItemActivity.class);
        intent.putExtra(MOVIE_EXTRA, movie);
        intent.putExtra(POSITION_EXTRA, position);
        launcher.launch(intent);
    }

    @Override
    public void onMovieDeleteRequest(int position) {
        confirmDelete(position);   // Delete button on the card
    }


    private void setupSwipeToDelete() {
        final ColorDrawable background = new ColorDrawable(
                MaterialColors.getColor(this, androidx.appcompat.R.attr.colorError, 0xFFD32F2F));
        final Drawable icon = ContextCompat.getDrawable(this, android.R.drawable.ic_menu_delete);
        if (icon != null) {
            icon.mutate().setTint(
                    MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnError, 0xFFFFFFFF));
        }
        final int iconMargin = (int) (24 * getResources().getDisplayMetrics().density);

        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {

            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView,
                                  @NonNull RecyclerView.ViewHolder viewHolder,
                                  @NonNull RecyclerView.ViewHolder target) {
                return false;   // no drag & drop
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    confirmDelete(position);
                }
            }

            /** Paints a red background with a trash icon behind the card while it is swiped. */
            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView,
                                    @NonNull RecyclerView.ViewHolder viewHolder,
                                    float dX, float dY, int actionState, boolean isCurrentlyActive) {
                View item = viewHolder.itemView;
                if (dX < 0) {
                    background.setBounds(item.getRight() + (int) dX, item.getTop(),
                            item.getRight(), item.getBottom());
                    background.draw(c);

                    if (icon != null) {
                        int iconTop = item.getTop() + (item.getHeight() - icon.getIntrinsicHeight()) / 2;
                        int iconRight = item.getRight() - iconMargin;
                        int iconLeft = iconRight - icon.getIntrinsicWidth();
                        if (iconLeft > item.getRight() + dX) {   // draw only once it's uncovered
                            icon.setBounds(iconLeft, iconTop, iconRight, iconTop + icon.getIntrinsicHeight());
                            icon.draw(c);
                        }
                    }
                }
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }
        };

        new ItemTouchHelper(callback).attachToRecyclerView(recyclerView);
    }

    // ---------- Confirm → delete → undo ----------

    private void confirmDelete(int position) {
        Movie movie = viewModel.getMovie(position);
        new MaterialAlertDialogBuilder(this)
                .setTitle("Delete movie?")
                .setMessage("\"" + movie.getTitle() + "\" will be removed from your list.")
                .setIcon(android.R.drawable.ic_menu_delete)
                .setPositiveButton("Delete", (dialog, which) -> deleteMovie(position))
                .setNegativeButton("Cancel", (dialog, which) -> restoreSwipedRow(position))
                .setOnCancelListener(dialog -> restoreSwipedRow(position))   // Back or tap outside
                .show();
    }

    /** A swiped row stays off-screen until the adapter redraws it. */
    private void restoreSwipedRow(int position) {
        movieAdapter.notifyItemChanged(position);
    }

    private void deleteMovie(int position) {
        final Movie removed = viewModel.deleteMovie(position);

        Snackbar.make(recyclerView, "\"" + removed.getTitle() + "\" deleted", Snackbar.LENGTH_LONG)
                .setAction("Undo", v -> {
                    int restoreAt = viewModel.restoreMovie(position, removed);
                    recyclerView.scrollToPosition(restoreAt);
                })
                .show();
    }
}
