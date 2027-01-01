package com.kanikilogistics.game;

import android.os.Bundle;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;

public class MainActivity extends AndroidApplication {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AndroidApplicationConfiguration config =
                new AndroidApplicationConfiguration();

        config.useImmersiveMode = true;
        config.numSamples = 2;

        initialize(new KanikiLogisticsGame(), config);
    }
}