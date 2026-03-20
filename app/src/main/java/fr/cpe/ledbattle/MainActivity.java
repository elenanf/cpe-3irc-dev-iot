package fr.cpe.ledbattle;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.ToggleButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class MainActivity extends AppCompatActivity {

    private SensorEventListener listener;
    private SensorManager sensorManager;
    private Sensor gyroscope;
    private TextView sensorValue;
    private EditText editTextIp;
    private EditText editTextPort;
    private Button buttonStartGame;
    private ToggleButton togglePlayer;
    private boolean gameStarted = false;
    private Button buttonReset;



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

        sensorValue = findViewById(R.id.textLastSensorValue);

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);

        editTextIp = findViewById(R.id.editTextIp);
        editTextPort = findViewById(R.id.editTextPort);
        buttonStartGame = findViewById(R.id.buttonStartGame);
        togglePlayer = findViewById(R.id.togglePlayer);
        //moveButton = findViewById(R.id.move);
        buttonReset = findViewById(R.id.buttonReset);


        buttonStartGame.setOnClickListener(v -> {
            gameStarted = true;
            buttonReset.setVisibility(View.VISIBLE);
        });

        buttonReset.setOnClickListener(v -> {
            gameStarted = false;
            new Thread(() -> sendUdp("(0)")).start();
        });

        listener = new SensorEventListener() {
            @Override
            public void onSensorChanged(SensorEvent event) {
                float x = event.values[0];
                sensorValue.setText(String.format("X: %.2f", x));

                if (!gameStarted) return;

                String playerValue;
                if (togglePlayer.isChecked()) {
                    // joueur 2
                    if (x > 5.0f) {
                        playerValue = "(2)";
                    } else {
                        return;
                    }
                } else {
                    // joueur 1
                    if (x < -5.0f) {
                        playerValue = "(1)";
                    } else {
                        return;
                    }
                }

                new Thread(() -> sendUdp(playerValue)).start();
            }

            @Override
            public void onAccuracyChanged(Sensor sensor, int accuracy) {}
        };



    }

    private void sendUdp(String message) {
        DatagramSocket socket = null;
        try {
            socket = new DatagramSocket();
            String ipStr = editTextIp.getText().toString().trim();
            String portStr = editTextPort.getText().toString().trim();
            int port = Integer.parseInt(portStr);

            InetAddress address = InetAddress.getByName(ipStr);
            byte[] data = message.getBytes();
            DatagramPacket packet =
                    new DatagramPacket(data, data.length, address, port);
            socket.send(packet);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        }
    }


    @Override
    protected void onResume() {
        super.onResume();
        if (gyroscope != null) {
            sensorManager.registerListener(listener, gyroscope, SensorManager.SENSOR_DELAY_UI);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(listener);
    }
}