package model;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.google.gson.annotations.SerializedName;

public class Ingredient {
    @JsonProperty("_id")
    @SerializedName("_id")
    private String id;
    @JsonProperty("name")
    private String name;
    @JsonProperty("type")
    private String type;
    @JsonProperty("proteins")
    private int proteins;
    @JsonProperty("fat")
    private int fat;
    @JsonProperty("carbohydrates")
    private int carbohydrates;
    @JsonProperty("calories")
    private int calories;
    @JsonProperty("price")
    private int price;
    @JsonProperty("image")
    private String image;
    @JsonProperty("image_mobile")
    private String image_mobile;
    @JsonProperty("image_large")
    private String image_large;
    @JsonProperty("__v")
    private int __v;


    public Ingredient() {
    }

    public String getId() {
        return id;
    }
}
