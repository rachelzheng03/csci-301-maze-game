package edu.wm.cs.cs301.RachelZheng;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

public class GeneratingActivity extends AppCompatActivity {

    RadioGroup radioGroup;
    RadioButton radioButton;
    String driver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_generating);

        radioGroup=findViewById(R.id.radioGroupDriver);

    }


    public void selectButton(View view) {
        int radioId=radioGroup.getCheckedRadioButtonId();
        radioButton=findViewById(radioId);
        driver= (String) radioButton.getText();
        Toast.makeText(this, "Driver: "+driver, Toast.LENGTH_LONG).show();
        Log.v("GeneratingActivity", "Driver: "+driver);


    }
}