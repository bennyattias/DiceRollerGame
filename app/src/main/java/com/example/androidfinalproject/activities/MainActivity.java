package com.example.androidfinalproject.activities;

import static androidx.preference.PreferenceManager.getDefaultSharedPreferences;

import android.os.Build;
import android.os.Bundle;

import com.example.androidfinalproject.lib.Utils;
import com.example.androidfinalproject.models.DiceRoll;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.appbar.MaterialToolbar;

import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.Spinner;
import android.widget.TextView;

import com.example.androidfinalproject.databinding.ActivityMainBinding;

import com.example.androidfinalproject.R;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private Spinner mSpinner;
    private DiceRoll mDiceRoll;
    private ArrayList<Integer> mNumberHistory;
    private final String mKEY = "KEY";

    private int rollNumber;
    private TextView mTvResult;

    @Override
    protected void onCreate (Bundle savedInstanceState) {
        super.onCreate (savedInstanceState);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            getWindow().getAttributes().layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
        }

        setContentView (R.layout.activity_main);
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        FloatingActionButton fab = findViewById(R.id.fab);
        mTvResult = findViewById(R.id.tv_result);

        mDiceRoll = new DiceRoll();
        initializeHistoryList(savedInstanceState, mKEY);

        mSpinner = findViewById(R.id.spinner_dice_count);

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int diceCount = mSpinner.getSelectedItemPosition() + 1;
                mDiceRoll.setNumberOfDice(diceCount);
                rollNumber = mDiceRoll.rollDice();
                mNumberHistory.add(rollNumber);
                mTvResult.setText(String.valueOf(rollNumber));
                Snackbar.make (toolbar,"Nice Roll", Snackbar.LENGTH_SHORT).show ();
            }
        });


    }

    @Override
    protected void onStop() {
        super.onStop();
        String json = Utils.getJSONStringFromNumberList(mNumberHistory);
        getDefaultSharedPreferences(this)
                .edit()
                .putString(mKEY, json)
                .apply();
    }

    private void initializeHistoryList (Bundle savedInstanceState, String key)
    {
        if (savedInstanceState != null) {
            mNumberHistory = savedInstanceState.getIntegerArrayList (key);
        }
        else {
            String history = getDefaultSharedPreferences (this).getString (key, null);
            mNumberHistory = history == null ?
                    new ArrayList<> () : Utils.getNumberListFromJSONString (history);
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putIntegerArrayList(mKEY, mNumberHistory);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.show_history_setting) {
            Utils.showInfoDialog (MainActivity.this,
                    "History", mNumberHistory.toString());
            return true;
        } else if (id == R.id.clear_history_setting) {
            mNumberHistory.clear();
            return true;
        } else if (id == R.id.about) {
            showAbout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAbout() {
        Utils.showInfoDialog(this, "About Dice Roll Game",
                getString(R.string.about_text));
    }
}