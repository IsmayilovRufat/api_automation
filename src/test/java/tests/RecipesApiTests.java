package tests;

import api.RecipesApi;
import io.qameta.allure.testng.AllureTestNg;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.List;

import static config.JsonLoader.loadJson;

@Listeners({AllureTestNg.class})
public class RecipesApiTests {

    private RecipesApi recipesApi;

    @BeforeClass
    public void setUp() {
        recipesApi = new RecipesApi();
    }

    @Test
    public void getAllRecipes_shouldReturnNonEmptyList() {
        Response response = recipesApi.getAllRecipes();
        Assert.assertEquals(response.statusCode(), 200);

        JsonPath json = response.jsonPath();
        List<Object> recipes = json.getList("recipes");
        int total = json.getInt("total");

        Assert.assertTrue(recipes.size() > 0, "Recipes list should not be empty");
        Assert.assertTrue(total > 0, "Total should be greater than 0");
    }

    @Test
    public void getRecipeById_shouldReturnCorrectRecipe() {
        int id = 1;

        Response response = recipesApi.getRecipeById(id);
        Assert.assertEquals(response.statusCode(), 200);

        JsonPath json = response.jsonPath();
        Assert.assertEquals((int) json.getInt("id"), id);
        Assert.assertNotNull(json.getString("name"), "Recipe name should not be null");
    }

    @Test
    public void searchRecipes_shouldReturnResults() {
        String query = "Margherita";

        Response response = recipesApi.searchRecipes(query);
        Assert.assertEquals(response.statusCode(), 200);

        JsonPath json = response.jsonPath();
        List<Object> recipes = json.getList("recipes");
        Assert.assertTrue(recipes.size() > 0, "Search should return at least one recipe");
    }

    @Test
    public void limitSkipSelect_shouldRespectQueryParameters() {
        int limit = 10;
        int skip = 10;

        Response response = recipesApi.getRecipesByLimitSkipSelect(limit, skip);
        Assert.assertEquals(response.statusCode(), 200);

        JsonPath json = response.jsonPath();
        List<?> recipes = json.getList("recipes");
        Assert.assertEquals(recipes.size(), limit, "Returned recipes count should match limit");
    }

    @Test
    public void sortByNameAscending_shouldReturnSortedList() {
        Response response = recipesApi.getRecipesSortedByNameAsc();
        Assert.assertEquals(response.statusCode(), 200);

        JsonPath json = response.jsonPath();
        List<String> names = json.getList("recipes.name");
        List<String> sorted = names.stream().sorted(String.CASE_INSENSITIVE_ORDER).toList();

        Assert.assertEquals(names, sorted, "Recipes should be sorted by name ascending");
    }

    @Test
    public void getAllTags_shouldReturnNonEmptyList() {
        Response response = recipesApi.getAllTags();
        Assert.assertEquals(response.statusCode(), 200);

        JsonPath json = response.jsonPath();
        List<String> tags = json.getList("$");
        Assert.assertTrue(tags.size() > 0, "Tags list should not be empty");
    }

    @Test
    public void getRecipesByTag_shouldAllContainTag() {
        String tag = "Pakistani";

        Response response = recipesApi.getRecipesByTag(tag);
        Assert.assertEquals(response.statusCode(), 200);

        JsonPath json = response.jsonPath();
        List<List<String>> tagsPerRecipe = json.getList("recipes.tags");
        for (List<String> recipeTags : tagsPerRecipe) {
            boolean contains = recipeTags.stream().anyMatch(t -> t.equalsIgnoreCase(tag));
            Assert.assertTrue(contains, "Each recipe should contain tag: " + tag);
        }
    }

    @Test
    public void getRecipesByMealType_shouldAllContainMealType() {
        String mealType = "snack";

        Response response = recipesApi.getRecipesByMealType(mealType);
        Assert.assertEquals(response.statusCode(), 200);

        JsonPath json = response.jsonPath();
        List<List<String>> mealTypesPerRecipe = json.getList("recipes.mealType");
        for (List<String> recipeMealTypes : mealTypesPerRecipe) {
            boolean contains = recipeMealTypes.stream().anyMatch(mt -> mt.equalsIgnoreCase(mealType));
            Assert.assertTrue(contains, "Each recipe should contain meal type: " + mealType);
        }
    }

    @Test
    public void addRecipe_shouldCreateRecipe() {
        String jsonBody = loadJson("add-recipe.json");
        Response createResponse = recipesApi.addRecipe(jsonBody);
        int status = createResponse.statusCode();
        Assert.assertTrue(status == 200 || status == 201, "Status code should be 200 or 201");

        JsonPath createJson = createResponse.jsonPath();
        int id = createJson.getInt("id");
        Assert.assertTrue(id > 0, "Id should be > 0");
        Assert.assertEquals(createJson.getString("name"), "Tasty Pizza");
    }

    @Test
    public void updateRecipeWithPut_shouldUpdateName() {
        int id = 1;

        String jsonBody = loadJson("update-recipe.json");
        Response response = recipesApi.updateRecipeByIdPut(id, jsonBody);
        Assert.assertEquals(response.statusCode(), 200);

        JsonPath json = response.jsonPath();
        Assert.assertEquals(json.getString("name"), "Tasty Pizza");
    }

    @Test
    public void updateRecipeWithPatch_shouldUpdateName() {
        int id = 1;

        String jsonBody = loadJson("patch-recipe-name.json");
        Response response = recipesApi.updateRecipeByIdPatch(id, jsonBody);
        Assert.assertEquals(response.statusCode(), 200);

        JsonPath json = response.jsonPath();
        Assert.assertEquals(json.getString("name"), "Tasty Pizza");
    }

    @Test
    public void deleteRecipe_shouldReturnSuccess() {
        int id = 1;

        Response response = recipesApi.deleteRecipeById(id);
        Assert.assertEquals(response.statusCode(), 200);

        JsonPath json = response.jsonPath();
        Assert.assertEquals((int) json.getInt("id"), id);
    }
}

