package org.urlshortener.services;

import org.springframework.stereotype.Service;
import org.urlshortener.annotation.LogExecutionTiming;

@Service
public class Base62Service {

    private  final String ALPHABET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private  final int BASE = ALPHABET.length(); // 62

    @LogExecutionTiming
    public  String encode(long number) {
        if (number < 0) {
            throw new IllegalArgumentException("Number must be non-negative");
        }
        if (number == 0) {
            return String.valueOf(ALPHABET.charAt(0));
        }

        StringBuilder sb = new StringBuilder();
        while (number > 0) {
            int remainder = (int) (number % BASE);
            sb.append(ALPHABET.charAt(remainder));
            number /= BASE;
        }
        return sb.reverse().toString();
    }

    public  long decode(String encoded) {
        if (encoded == null || encoded.isEmpty()) {
            throw new IllegalArgumentException("Input cannot be null or empty");
        }

        long result = 0;
        for (int i = 0; i < encoded.length(); i++) {
            int index = ALPHABET.indexOf(encoded.charAt(i));
            if (index == -1) {
                throw new IllegalArgumentException("Invalid Base62 character: " + encoded.charAt(i));
            }
            result = Math.addExact(Math.multiplyExact(result, BASE), index);
        }
        return result;
    }
}
