package com.theworld.testing;

import com.theworld.validation.RejectedArgumentException;
import com.theworld.validation.RejectedStateException;
import com.theworld.validation.RejectionReason;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;

public final class Rejections {

    private Rejections() {
    }

    public static void assertRejected(Class<? extends RuntimeException> type, RejectionReason reason,
                                      ThrowingCallable call) {
        assertRejection(catchThrowable(call), type, reason);
    }

    public static void assertRejection(Throwable thrown, Class<? extends RuntimeException> type,
                                       RejectionReason reason) {
        assertThat(thrown).as("rejection").isExactlyInstanceOf(type);
        assertThat(reasonOf(thrown)).as("rejection reason").isEqualTo(reason);
    }

    private static RejectionReason reasonOf(Throwable thrown) {
        if (thrown instanceof RejectedArgumentException rejection) {
            return rejection.reason();
        }

        if (thrown instanceof RejectedStateException rejection) {
            return rejection.reason();
        }

        throw new AssertionError("not a rejection: " + thrown);
    }

}
