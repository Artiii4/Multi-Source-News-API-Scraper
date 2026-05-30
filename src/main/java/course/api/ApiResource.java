package course.api;

import course.ApiClass;

import java.util.List;

public interface ApiResource {
    List<String> getUrls();
    ApiClass getType();
}