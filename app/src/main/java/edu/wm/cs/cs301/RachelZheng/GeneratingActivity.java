package edu.wm.cs.cs301.RachelZheng;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Timer;
import java.util.TimerTask;

public class GeneratingActivity extends AppCompatActivity {

    static final String MAZE_DRIVER="edu.wm.cs.cs301.RachelZheng.MAZE_DRIVER";
    RadioGroup radioGroupForDriver;
    RadioGroup radioGroupForRobotConfig;
    RadioButton radioButtonDriver;
    RadioButton radioButtonRobotConfig;
    ProgressBar progressBar;
    int counter;
    String driver;
    String robotConfiguration;
    private volatile boolean threadStopped=false;
    Thread mazeThread;
    TextView progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_generating);

        progress=findViewById(R.id.progressNum);
        try {
            updateProgress();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        startThread();
        radioGroupForDriver=findViewById(R.id.radioGroupDriver);
        radioGroupForRobotConfig=findViewById(R.id.radioGroupRobot);

    }

    public void startThread() {
        threadStopped = false;
        ExampleRunnable mazeBuilder = new ExampleRunnable();
        mazeThread = new Thread(mazeBuilder);
        mazeThread.start();
    }

    class ExampleRunnable implements Runnable {
        ExampleRunnable() {
        }

        @Override
        public void run() {
            Log.v("GeneratingActivity", "Background thread is starting");
            try {
                Thread.sleep(100000);
                threadStopped=true;
                Handler threadHandler = new Handler(Looper.getMainLooper());
                threadHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        progressBar.setProgress(100);
                        progress.setText("100%");
                        if (driver!=null){
                            if(driver.equals("Manual")){
                                switchToPlayManually();
                            }
                            else{
                                if(robotConfiguration!=null)
                                    switchToPlayAnimation();
                                else{
                                    Toast.makeText(getApplicationContext(), "You must select a robot configuration option to continue!", Toast.LENGTH_LONG).show();
                                }
                            }
                        }
                        else{
                            Toast.makeText(getApplicationContext(), "You must select a driver and robot configuration option to continue!", Toast.LENGTH_LONG).show();
                        };
                    }
                });
            } catch (InterruptedException e) {
                e.printStackTrace();
                return;
            }
            Log.v("GeneratingActivity", "Background thread has finished running");
        }
    }

    private void switchToPlayAnimation() {
        Intent intent=new Intent(this, PlayAnimationActivity.class);
        intent.putExtra(MAZE_DRIVER, driver);
        startActivity(intent);
    }

    private void switchToPlayManually() {
        Intent intent=new Intent(this, PlayManuallyActivity.class);
        intent.putExtra(MAZE_DRIVER, driver);
        startActivity(intent);
    }

    private void updateProgress() throws InterruptedException {
        progressBar=(ProgressBar) findViewById(R.id.progressBar);
        final Timer timer = new Timer();
        TimerTask timerTask = new TimerTask() {
            @Override
            public void run()
            {
                counter++;
                progressBar.setProgress(counter);
                Handler threadHandler = new Handler(Looper.getMainLooper());
                threadHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        progress.setText(counter+"%");                    }
                });

                if(counter == 99)
                    timer.cancel();
            }
        };
        timer.schedule(timerTask,0,1000);
    }


    public void clickDriverButton(View view) {
        int radioId=radioGroupForDriver.getCheckedRadioButtonId();
        radioButtonDriver=findViewById(radioId);
        driver= (String) radioButtonDriver.getText();
        Toast.makeText(this, "Driver: "+driver, Toast.LENGTH_LONG).show();
        Log.v("GeneratingActivity", "Driver: "+driver);
        if(progressBar.getProgress()==100) {
            if (driver.equals("Manual"))
                switchToPlayManually();
            else if (robotConfiguration != null) {
                switchToPlayAnimation();
            }
        }
        else{
            Toast.makeText(getApplicationContext(), "Please wait for maze to finish building", Toast.LENGTH_LONG).show();
            }

    }


    public void clickRobotConfigButton(View view) {
        int radioId=radioGroupForRobotConfig.getCheckedRadioButtonId();
        radioButtonRobotConfig=findViewById(radioId);
        robotConfiguration= (String) radioButtonRobotConfig.getText();
        Toast.makeText(this, "Robot Sensor State: "+robotConfiguration, Toast.LENGTH_LONG).show();
        Log.v("GeneratingActivity", "Robot Sensor State: "+robotConfiguration);
        if(progressBar.getProgress()==100) {
            if (driver.equals("Manual"))
                switchToPlayManually();
            else  {
                switchToPlayAnimation();
            }
        }
        else{
            Toast.makeText(getApplicationContext(), "Please wait for maze to finish building", Toast.LENGTH_LONG).show();
        }


    }
}