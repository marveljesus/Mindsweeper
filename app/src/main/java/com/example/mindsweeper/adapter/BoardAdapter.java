package com.example.mindsweeper.adapter;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.mindsweeper.R;
import com.example.mindsweeper.model.Cell;
import com.example.mindsweeper.viewmodel.GameViewModel;

public class BoardAdapter extends RecyclerView.Adapter<BoardAdapter.CellViewHolder> {
    private Context context;
    private GameViewModel viewModel;
    private OnCellClickListener listener;

    public interface OnCellClickListener {
        void onCellClick(int x, int y);      // 单击
        void onCellLongClick(int x, int y);  // 长按
    }

    public BoardAdapter(Context context, GameViewModel viewModel, OnCellClickListener listener) {
        this.context = context;
        this.viewModel = viewModel;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CellViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.cell_item, parent, false);
        return new CellViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CellViewHolder holder, int position) {
        if (viewModel.getBoard() == null) return;

        int rows = viewModel.getBoard().getRows();
        int cols = viewModel.getBoard().getCols();
        int x = position / cols;
        int y = position % cols;

        Cell cell = viewModel.getBoard().getGrid()[x][y];

        // 调整单元格大小 - 根据难度动态调整
        DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
        int screenWidth = displayMetrics.widthPixels;

        // 根据难度调整内边距
        int padding;
        if (cols <= 9) {
            padding = 60; // 初级（9x9）：更多内边距，格子更大
        } else if (cols <= 16) {
            padding = 40; // 中级（16x16）：适中内边距
        } else {
            padding = 20; // 高级（16x30）：较少内边距
        }

        // 计算单元格大小，确保最小尺寸
        int cellSize = (screenWidth - padding) / cols;
        int minCellSize = 40; // 最小40dp
        int maxCellSize = 80; // 最大80dp

        // 转换dp到像素
        int minCellSizePx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, minCellSize, displayMetrics);
        int maxCellSizePx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, maxCellSize, displayMetrics);

        // 限制单元格大小范围
        if (cellSize < minCellSizePx) cellSize = minCellSizePx;
        if (cellSize > maxCellSizePx) cellSize = maxCellSizePx;

        Log.d("BoardAdapter", "单元格大小: " + cellSize + "px, 列数: " + cols);

        ViewGroup.LayoutParams params = holder.cellCard.getLayoutParams();
        params.width = cellSize;
        params.height = cellSize;
        holder.cellCard.setLayoutParams(params);

        // 更新单元格显示
        updateCellDisplay(holder, cell, x, y);

        // 存储坐标
        holder.x = x;
        holder.y = y;

        // 设置点击监听器
        holder.cellCard.setOnClickListener(v -> {
            Log.d("BoardAdapter", "单击格子 (" + holder.x + ", " + holder.y + ")");
            if (listener != null) {
                listener.onCellClick(holder.x, holder.y);
            }
        });

        // 设置长按监听器
        holder.cellCard.setOnLongClickListener(v -> {
            Log.d("BoardAdapter", "长按格子 (" + holder.x + ", " + holder.y + ")");
            if (listener != null) {
                listener.onCellLongClick(holder.x, holder.y);
                return true;
            }
            return false;
        });
    }

    private void updateCellDisplay(CellViewHolder holder, Cell cell, int x, int y) {
        // 重置显示
        holder.tvCell.setText("");
        holder.tvCell.setTextColor(Color.BLACK);
        holder.cellCard.setCardBackgroundColor(Color.parseColor("#E0E0E0"));

        // 设置圆角
        holder.cellCard.setRadius(4f);

        if (cell.isRevealed()) {
            // 已打开的格子 - 浅灰色背景
            holder.cellCard.setCardBackgroundColor(Color.parseColor("#F5F5F5"));

            if (cell.isMine()) {
                // 地雷 - 红色背景，显示💣
                holder.tvCell.setText("💣");
                holder.tvCell.setTextSize(14);
                holder.cellCard.setCardBackgroundColor(Color.parseColor("#F44336"));
                holder.tvCell.setTextColor(Color.WHITE);
            } else {
                // 数字或空白
                int adjacent = cell.getAdjacentMines();
                if (adjacent > 0) {
                    // 显示数字，并设置颜色
                    holder.tvCell.setText(String.valueOf(adjacent));
                    holder.tvCell.setTextSize(16);
                    holder.tvCell.setTypeface(null, Typeface.BOLD);

                    // 设置数字颜色
                    switch (adjacent) {
                        case 1: holder.tvCell.setTextColor(Color.BLUE); break;
                        case 2: holder.tvCell.setTextColor(Color.GREEN); break;
                        case 3: holder.tvCell.setTextColor(Color.RED); break;
                        case 4: holder.tvCell.setTextColor(Color.parseColor("#7B1FA2")); break; // 紫色
                        case 5: holder.tvCell.setTextColor(Color.parseColor("#FF8F00")); break; // 橙色
                        case 6: holder.tvCell.setTextColor(Color.parseColor("#0097A7")); break; // 青色
                        case 7: holder.tvCell.setTextColor(Color.parseColor("#5D4037")); break; // 棕色
                        case 8: holder.tvCell.setTextColor(Color.GRAY); break;
                        default: holder.tvCell.setTextColor(Color.BLACK);
                    }
                } else {
                    // 空白格子 - 什么都不显示，保持浅灰色
                    holder.tvCell.setText("");
                }
            }
        } else {
            // 未打开的格子 - 深灰色背景
            holder.cellCard.setCardBackgroundColor(Color.parseColor("#C0C0C0"));

            if (cell.isFlagged()) {
                // 插旗 - 显示🚩
                holder.tvCell.setText("🚩");
                holder.tvCell.setTextSize(14);
                holder.tvCell.setTextColor(Color.BLUE);
            } else if (cell.isQuestion()) {
                // 问号 - 显示?
                holder.tvCell.setText("?");
                holder.tvCell.setTextSize(16);
                holder.tvCell.setTextColor(Color.parseColor("#FF9800"));
                holder.tvCell.setTypeface(null, Typeface.BOLD);
            } else {
                // 普通未打开格子 - 显示小点表示可点击
                holder.tvCell.setText("·");
                holder.tvCell.setTextSize(8);
                holder.tvCell.setTextColor(Color.parseColor("#888888"));
            }
        }
    }

    private void setNumberColor(TextView textView, int number) {
        int colorRes;
        switch (number) {
            case 1: colorRes = R.color.number_1; break; // 蓝色
            case 2: colorRes = R.color.number_2; break; // 绿色
            case 3: colorRes = R.color.number_3; break; // 红色
            case 4: colorRes = R.color.number_4; break; // 紫色
            case 5: colorRes = R.color.number_5; break; // 橙色
            case 6: colorRes = R.color.number_6; break; // 青色
            case 7: colorRes = R.color.number_7; break; // 棕色
            case 8: colorRes = R.color.number_8; break; // 灰色
            default: colorRes = R.color.text_primary;
        }
        textView.setTextColor(context.getColor(colorRes));
    }

    @Override
    public int getItemCount() {
        if (viewModel == null || viewModel.getBoard() == null) {
            return 0;
        }
        return viewModel.getBoard().getRows() * viewModel.getBoard().getCols();
    }

    static class CellViewHolder extends RecyclerView.ViewHolder {
        com.google.android.material.card.MaterialCardView cellCard;
        TextView tvCell;
        int x, y;

        public CellViewHolder(@NonNull View itemView) {
            super(itemView);
            cellCard = itemView.findViewById(R.id.cellCard);
            tvCell = itemView.findViewById(R.id.tvCell);
        }
    }
}