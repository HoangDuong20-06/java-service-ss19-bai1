package org.test.bai1;

import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) {

        TokenService tokenService = new TokenService();

        String token =
                tokenService.generateAccessToken("admin");

        System.out.println("Generated Token:");
        System.out.println(token);

        System.out.println();

        System.out.println(
                "Expiration Time (ms): "
                        + tokenService.getExpirationTime());

        System.out.println(
                "Expiration Time (minutes): "
                        + TimeUnit.MILLISECONDS.toMinutes(
                        tokenService.getExpirationTime()));

        System.out.println();

        System.out.println(
                "Token valid? "
                        + tokenService.validateToken(token));
    }
}
