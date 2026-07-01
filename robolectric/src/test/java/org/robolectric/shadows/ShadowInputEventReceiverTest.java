package org.robolectric.shadows;

import static com.google.common.truth.Truth.assertThat;

import android.os.Looper;
import android.view.InputChannel;
import android.view.InputEventReceiver;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import dalvik.system.CloseGuard;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Tests for {@link ShadowInputEventReceiver}. */
@RunWith(AndroidJUnit4.class)
public class ShadowInputEventReceiverTest {

  static class MyInputEventReceiver extends InputEventReceiver {

    public MyInputEventReceiver(InputChannel inputChannel, Looper looper) {
      super(inputChannel, looper);
    }

    @Override
    protected void finalize() throws Throwable {
      super.finalize();
    }
  }

  @Test
  public void closeGuard_autoCloses() throws Throwable {
    final AtomicBoolean closeGuardWarned = new AtomicBoolean(false);
    CloseGuard.Reporter originalReporter = CloseGuard.getReporter();
    try {
      CloseGuard.setReporter((s, throwable) -> closeGuardWarned.set(true));
      InputChannel[] channels = InputChannel.openInputChannelPair("TestChannel");
      new MyInputEventReceiver(channels[0], Looper.getMainLooper()).finalize();
      channels[1].dispose();
      assertThat(closeGuardWarned.get()).isFalse();
    } finally {
      CloseGuard.setReporter(originalReporter);
    }
  }
}
