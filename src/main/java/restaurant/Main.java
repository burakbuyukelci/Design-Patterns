package restaurant;

import restaurant.cli.RestaurantCli;

import java.io.IOException;

/**
 * Application entry point launching the interactive Restaurant CLI.
 */
public class Main {

    public static void main(String[] args) throws IOException {
        RestaurantCli cli = new RestaurantCli();
        cli.run(System.in);
    }
}
