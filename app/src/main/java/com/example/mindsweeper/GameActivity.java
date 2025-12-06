package com.example.mindsweeper;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import com.example.mindsweeper.R;
import com.example.mindsweeper.R;
import com.example.mindsweeper.adapter.BoardAdapter;
import com.example.mindsweeper.model.Board;
import com.example.mindsweeper.model.Difficulty;
import com.example.mindsweeper.viewmodel.GameViewModel;

public class GameActivity extends AppCompatActivity implements BoardAdapter.OnCellClickListener {
    private GameViewModel viewModel;
    private RecyclerView recyclerView;
    private BoardAdapter adapter;
    private TextView tvMines, tvTimer, tvStatus;
    private Button btnRestart, btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        // 获取难度
        Difficulty difficulty = (Difficulty) getIntent().getSerializableExtra("DIFFICULTY");
        if (difficulty == null) {
            difficulty = Difficulty.BEGINNER;
        }

        Log.d("GameActivity", "游戏开始: " + difficulty.name() +
                " (" + difficulty.getRows() + "x" + difficulty.getCols() + ")");

        // 初始化 ViewModel
        viewModel = new ViewModelProvider(this).get(GameViewModel.class);
        viewModel.initGame(difficulty);

        // 初始化 UI
        initializeViews();

        // 设置 RecyclerView
        setupRecyclerView(difficulty);

        // 设置观察者
        setupObservers();

        // 设置按钮事件
        setupButtonListeners();
    }

    private void initializeViews() {
        recyclerView = findViewById(R.id.recyclerView);
        tvMines = findViewById(R.id.tvMines);
        tvTimer = findViewById(R.id.tvTimer);
        tvStatus = findViewById(R.id.tvStatus);
        btnRestart = findViewById(R.id.btnRestart);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupRecyclerView(Difficulty difficulty) {
        adapter = new BoardAdapter(this, viewModel, this);
        GridLayoutManager layoutManager = new GridLayoutManager(this, difficulty.getCols());
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
        recyclerView.setHasFixedSize(true);
    }

    private void setupObservers() {
        // 观察游戏板更新
        viewModel.getBoardLiveData().observe(this, board -> {
            adapter.notifyDataSetChanged();
            updateMinesCount();
            updateGameStatus();
        });

        // 观察计时器
        viewModel.getTimerLiveData().observe(this, seconds -> {
            long minutes = seconds / 60;
            long remainingSeconds = seconds % 60;
            tvTimer.setText(String.format("%02d:%02d", minutes, remainingSeconds));
        });

        // 观察游戏结束
        viewModel.getGameOverLiveData().observe(this, gameOver -> {
            if (gameOver) {
                showGameOverDialog();
            }
        });

        // 观察游戏获胜
        viewModel.getGameWonLiveData().observe(this, gameWon -> {
            if (gameWon) {
                showWinDialog();
            }
        });
    }

    private void setupButtonListeners() {
        btnRestart.setOnClickListener(v -> {
            Log.d("GameActivity", "重新开始游戏");
            viewModel.restartGame();
            tvStatus.setText("游戏重新开始");
        });

        btnBack.setOnClickListener(v -> {
            showExitDialog();
        });
    }

    @Override
    public void onCellClick(int x, int y) {
        Log.d("GameActivity", "单击格子 (" + x + ", " + y + ")");

        // 显示操作提示
        showOperationHint("单击：打开格子");

        // 执行点击
        viewModel.revealCell(x, y);
    }

    @Override
    public void onCellLongClick(int x, int y) {
        Log.d("GameActivity", "长按格子 (" + x + ", " + y + ")");

        // 显示操作提示
        showOperationHint("长按：插旗标记可疑地雷");

        // 执行长按
        viewModel.toggleFlag(x, y);
    }

    private void updateMinesCount() {
        if (viewModel.getBoard() != null) {
            int remaining = viewModel.getBoard().getRemainingMines();
            tvMines.setText(String.valueOf(remaining));
        }
    }

    private void updateGameStatus() {
        if (viewModel.getBoard() != null) {
            if (viewModel.getBoard().isGameOver()) {
                tvStatus.setText("游戏结束 - 踩到地雷！");
            } else if (viewModel.getBoard().isGameWon()) {
                tvStatus.setText("恭喜！游戏胜利！");
            } else {
                int revealed = viewModel.getBoard().getRevealedCells();
                int total = viewModel.getBoard().getRows() * viewModel.getBoard().getCols();
                int mines = viewModel.getBoard().getTotalMines();
                tvStatus.setText(String.format("已打开: %d/%d", revealed, total - mines));
            }
        }
    }

    private void showOperationHint(String message) {
        // 临时显示操作提示（3秒）
        String originalText = tvStatus.getText().toString();
        tvStatus.setText(message);

        new Handler().postDelayed(() -> {
            updateGameStatus();
        }, 3000);
    }

    private void showGameOverDialog() {
        new AlertDialog.Builder(this)
                .setTitle("💥 游戏结束")
                .setMessage("很遗憾，您踩到了地雷！")
                .setPositiveButton("再试一次", (dialog, which) -> viewModel.restartGame())
                .setNegativeButton("返回菜单", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }

    private void showWinDialog() {
        long finalTime = viewModel.getFinalTime();
        long minutes = finalTime / 60;
        long seconds = finalTime % 60;
        String timeString = String.format("%02d:%02d", minutes, seconds);

        new AlertDialog.Builder(this)
                .setTitle("🎉 恭喜获胜！")
                .setMessage("您清除了所有地雷！\n用时: " + timeString)
                .setPositiveButton("再玩一次", (dialog, which) -> viewModel.restartGame())
                .setNegativeButton("返回菜单", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }

    private void showExitDialog() {
        new AlertDialog.Builder(this)
                .setTitle("退出游戏")
                .setMessage("确定要退出当前游戏吗？")
                .setPositiveButton("退出", (dialog, which) -> {
                    viewModel.stopTimer();
                    finish();
                })
                .setNegativeButton("取消", null)
                .show();
    }

}