package org.example.shopping.constants;

/**
 * Defines base paths used by the shopping REST controllers.
 *
 * @author dselent
 */
public final class ApiPathConstants
{
    private static final String API_BASE_PATH = "/api";

    /**
     * Base path for the users resource.
     */
    public static final String USERS_BASE_PATH = API_BASE_PATH + "/users";

    /**
     * Base path for the products resource.
     */
    public static final String PRODUCTS_BASE_PATH = API_BASE_PATH + "/products";

    /**
     * Base path for the orders resource.
     */
    public static final String ORDERS_BASE_PATH = API_BASE_PATH + "/orders";

    private ApiPathConstants()
    {
    }
}
