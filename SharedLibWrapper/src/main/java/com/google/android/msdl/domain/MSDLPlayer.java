package com.google.android.msdl.domain;

import android.os.Vibrator;

import com.google.android.msdl.data.model.MSDLToken;
import com.google.android.msdl.logging.MSDLEvent;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;

public interface MSDLPlayer {
    void playToken(MSDLToken token, InteractionProperties properties);

    List<MSDLEvent> getHistory();

    final class Companion {
        private Companion() {}

        public static MSDLPlayer createPlayer(
                Vibrator vibrator, Executor executor, Object useHapticFeedbackForToken) {
            return new MSDLPlayer() {
                @Override
                public void playToken(MSDLToken token, InteractionProperties properties) {}

                @Override
                public List<MSDLEvent> getHistory() {
                    return Collections.emptyList();
                }
            };
        }
    }
}
