package com.theworld.validation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

class RejectionReasonTest {

    @Test
    void anArgumentReasonCreatesARejectedArgumentException() {
        RuntimeException exception = TestReason.ARGUMENT_RULE.exception();

        assertThat(exception).isExactlyInstanceOf(RejectedArgumentException.class)
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void aStateReasonCreatesARejectedStateException() {
        RuntimeException exception = TestReason.STATE_RULE.exception();

        assertThat(exception).isExactlyInstanceOf(RejectedStateException.class)
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void anExceptionWithoutDetailCarriesTheReasonsMessage() {
        RuntimeException exception = TestReason.ARGUMENT_RULE.exception();

        assertThat(exception).hasMessage("argument rule broken");
    }

    @Test
    void aDetailIsAppendedToTheReasonsMessage() {
        RuntimeException exception = TestReason.STATE_RULE.exception(" from READY");

        assertThat(exception).hasMessage("state rule broken from READY");
    }

    @Test
    void aRejectedArgumentExceptionExposesItsReason() {
        RuntimeException exception = TestReason.ARGUMENT_RULE.exception(" but was -1");

        assertThat(exception).isInstanceOfSatisfying(RejectedArgumentException.class,
                rejection -> assertThat(rejection.reason()).isSameAs(TestReason.ARGUMENT_RULE));
    }

    @Test
    void aRejectedStateExceptionExposesItsReason() {
        RuntimeException exception = TestReason.STATE_RULE.exception();

        assertThat(exception).isInstanceOfSatisfying(RejectedStateException.class,
                rejection -> assertThat(rejection.reason()).isSameAs(TestReason.STATE_RULE));
    }

    @Test
    void rejectsANullReason() {
        assertThatNullPointerException().isThrownBy(() -> new RejectedArgumentException(null, ""));
        assertThatNullPointerException().isThrownBy(() -> new RejectedStateException(null, ""));
    }

    @Test
    void rejectsANullDetail() {
        assertThatNullPointerException().isThrownBy(() -> TestReason.ARGUMENT_RULE.exception(null));
        assertThatNullPointerException().isThrownBy(() -> TestReason.STATE_RULE.exception(null));
    }

    private enum TestReason implements RejectionReason {
        ARGUMENT_RULE(RejectionKind.ARGUMENT, "argument rule broken"),
        STATE_RULE(RejectionKind.STATE, "state rule broken");

        private final RejectionKind kind;
        private final String message;

        TestReason(RejectionKind kind, String message) {
            this.kind = kind;
            this.message = message;
        }

        @Override
        public String message() {
            return this.message;
        }

        @Override
        public RejectionKind kind() {
            return this.kind;
        }
    }

}
