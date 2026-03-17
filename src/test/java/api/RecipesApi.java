package api;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;
import static config.BaseUrlConfig.baseSpec;
import static config.RecipesEndpoints.*;
import static config.RecipesQueryParams.*;

public final class RecipesApi {

    private final RequestSpecification spec;

    public RecipesApi() {
        spec = baseSpec();
    }

    public Response getAllRecipes() {
        return given().spec(spec).when().get(RECIPES);
    }

    public Response getRecipeById(int id) {
        return given().spec(spec).when().get(RECIPE_BY_ID + id);
    }

    public Response searchRecipes(String query) {
        return given().spec(spec)
                .queryParam(Q, query)
                .when()
                .get(RECIPES_SEARCH);
    }

    public Response getRecipesByLimitSkipSelect(int limit, int skip) {
        return given().spec(spec)
                .queryParam(LIMIT, limit)
                .queryParam(SKIP, skip)
                .queryParam(SELECT, SELECT_NAME_IMAGE)
                .when()
                .get(RECIPES);
    }

    public Response getRecipesSortedByNameAsc() {
        return given().spec(spec)
                .queryParam(SORT_BY, SORT_BY_NAME)
                .queryParam(ORDER, ORDER_ASC)
                .when()
                .get(RECIPES);
    }

    public Response getAllTags() {
        return given().spec(spec).when().get(RECIPES_TAGS);
    }

    public Response getRecipesByTag(String tag) {
        return given().spec(spec).when().get(RECIPES_BY_TAG + tag);
    }

    public Response getRecipesByMealType(String mealType) {
        return given().spec(spec).when().get(RECIPES_BY_MEAL_TYPE + mealType);
    }

    public Response addRecipe(String jsonBody) {
        return given().spec(spec)
                .body(jsonBody)
                .when()
                .post(RECIPES_ADD);
    }

    public Response updateRecipeByIdPut(int id, String jsonBody) {
        return given().spec(spec)
                .body(jsonBody)
                .when()
                .put(RECIPE_BY_ID + id);
    }

    public Response updateRecipeByIdPatch(int id, String jsonBody) {
        return given().spec(spec)
                .body(jsonBody)
                .when()
                .patch(RECIPE_BY_ID + id);
    }

    public Response deleteRecipeById(int id) {
        return given().spec(spec)
                .when()
                .delete(RECIPE_BY_ID + id);
    }
}



