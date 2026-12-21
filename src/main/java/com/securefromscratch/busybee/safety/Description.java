package com.securefromscratch.busybee.safety;

import io.swagger.v3.oas.annotations.media.Schema;
import org.owasp.safetypes.exception.TypeValidationException;
import org.springframework.boot.context.properties.bind.ConstructorBinding;

@Schema(type = "String", description = "Task Name")
public class Description {
    private final String value;
    public static final int MIN_LENGTH = 1;
    public static final int MAX_LENGTH = 100;
    private static final String WELCOME_LIST = "1234567890abcdefghijklmnopqrstuvwzyzABCDEFGHIJKLMNOPQRSTUVWXYZ./?- ";

    @ConstructorBinding
    public Description(String value) throws IllegalArgumentException {
        this.value = value;
        isValid(value);
    }

    public Integer min() { return MIN_LENGTH; }

    public Integer max() { return MAX_LENGTH; }

    public static boolean isValid(String value) {
        if(value == null)
             throw new IllegalArgumentException("Description cannot be null");
        if(value.isBlank())
            throw new IllegalArgumentException("Description cannot be blank");
        if (value.length() < MIN_LENGTH || value.length() > MAX_LENGTH) {
            throw new IllegalArgumentException("Description length hads to be between " + MIN_LENGTH + " and " + MAX_LENGTH);
        }

        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (WELCOME_LIST.indexOf(c) == -1) {
                throw new IllegalArgumentException("Description cannot contain invalid charecters");
            }
        }
        return true;
    }

    public String get()
    {
        return value;
    }

    public String toString()
    {
        return value;
    }
}
