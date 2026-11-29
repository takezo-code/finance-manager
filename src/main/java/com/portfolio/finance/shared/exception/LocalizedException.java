package com.portfolio.finance.shared.exception;

import org.springframework.context.MessageSourceResolvable;
import org.springframework.context.support.DefaultMessageSourceResolvable;

import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Base for exceptions whose message is shown to the API client.
 *
 * The exception does NOT carry the final text. It carries a message code
 * ("account.has-transactions") and its arguments ("Main Checking"). The text is only chosen
 * in the web layer (GlobalExceptionHandler), in the client's language, from
 * messages.properties / messages_pt.properties.
 *
 * Front-end analogy: it is like i18next, where the code calls t("account.hasTransactions", { name })
 * and the translation files decide the words. Here the service decides WHAT happened, and the
 * web layer decides HOW to say it.
 *
 * An argument can itself be a message code (see {@link #translatable(String)}): Spring translates
 * it too, so "Conta com id 9 não encontrada" uses "Conta" and not "Account".
 */
public abstract class LocalizedException extends RuntimeException {

    private final String code;
    private final transient Object[] args;

    protected LocalizedException(String code, Object... args) {
        super(describe(code, args));
        this.code = code;
        this.args = args;
    }

    /** An argument that is a message code to be translated, not a literal value. */
    public static MessageSourceResolvable translatable(String code) {
        return new DefaultMessageSourceResolvable(code);
    }

    public String getCode() {
        return code;
    }

    public Object[] getArgs() {
        return args.clone();
    }

    /** Used by logs and tests: "account.has-transactions [Main Checking]". Never shown to the client. */
    private static String describe(String code, Object[] args) {
        if (args.length == 0) {
            return code;
        }
        String values = Arrays.stream(args)
                .map(arg -> arg instanceof MessageSourceResolvable resolvable ? resolvable.getCodes()[0] : String.valueOf(arg))
                .collect(Collectors.joining(", "));
        return code + " [" + values + "]";
    }
}
