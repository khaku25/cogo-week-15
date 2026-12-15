package com.example.cogopractice;
import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;

public class MainActivity extends Activity {
    // ② 상태: 화면 View와 각 칸의 숫자를 따로 보관
    static final boolean SECOND_ROUND = true;
    static final int ROWS = SECOND_ROUND ? 6 : 10;
    static final int COLS = 5;
    static final int FIRST = SECOND_ROUND ? 1 : 0;
    static final int LAST = SECOND_ROUND ? 50 : 9;
    int next;
    boolean started;
    final ArrayList<TextView> cells = new ArrayList<>();
    final ArrayList<Integer> values = new ArrayList<>();
    TableLayout board;
    TextView status;
    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        setContentView(R.layout.activity_main);
        board = findViewById(R.id.tlBoard);
        status = findViewById(R.id.tvStatus);
        findViewById(R.id.btnStart).setOnClickListener(v -> hideNumbers());
        findViewById(R.id.btnReset).setOnClickListener(v -> resetBoard());
        resetBoard();
    }
    void resetBoard() {
        cells.clear(); values.clear(); board.removeAllViews();
        next = FIRST; started = false;
        ArrayList<Integer> shuffled = new ArrayList<>();
        if (SECOND_ROUND) {
            for (int n = 1; n <= 25; n++) shuffled.add(n);
            for (int n = 0; n < 5; n++) shuffled.add(-1);
        } else {
            for (int n = 0; n < 10; n++) shuffled.add(n);
        }
        Collections.shuffle(shuffled);
        for (int row = 0; row < ROWS; row++) {
            TableRow rowView = new TableRow(this);
            int randomColumn = (int) (Math.random() * COLS);
            for (int col = 0; col < COLS; col++) {
                final int index = row * COLS + col;
                // 칸 index, 들어가는 숫자, 랜덤 열은 서로 다른 값
                int value = SECOND_ROUND ? shuffled.get(index) : (col == randomColumn ? shuffled.get(row) : -1);
                TextView cell = new TextView(this);
                cell.setText(value == -1 ? "·" : String.valueOf(value));
                cell.setTextSize(17);
                cell.setGravity(Gravity.CENTER);
                cell.setTextColor(Color.WHITE);
                cell.setBackgroundColor(value == -1 ? 0xFF354152 : 0xFF126674);
                int side = Math.min(Math.round(52 * getResources().getDisplayMetrics().density),
                    (getResources().getDisplayMetrics().widthPixels - Math.round(44 * getResources().getDisplayMetrics().density)) / COLS);
                TableRow.LayoutParams lp = new TableRow.LayoutParams(side, side);
                lp.setMargins(1, 1, 1, 1);
                cell.setOnClickListener(v -> check(index));
                cells.add(cell); values.add(value); rowView.addView(cell, lp);
            }
            rowView.setGravity(Gravity.CENTER_HORIZONTAL);
            board.addView(rowView);
        }
        status.setText("위치를 기억한 후 숫자 숨기기를 누르세요.");
    }
    void hideNumbers() {
        if (started) return;
        started = true;
        for (int i = 0; i < cells.size(); i++) {
            if (values.get(i) >= 0) cells.get(i).setText("?");
        }
        status.setText("다음 숫자: " + next);
    }
    void check(int index) {
        if (!started || next > LAST) return;
        int value = values.get(index);
        if (value < 0 || value != next) return;
        if (SECOND_ROUND && next <= 25) {
            values.set(index, value + 25);
            cells.get(index).setText(String.valueOf(value + 25));
        } else {
            cells.get(index).setVisibility(View.INVISIBLE);
        }
        next++;
        status.setText(next > LAST ? "완료" : "다음 숫자: " + next);
    }
}
