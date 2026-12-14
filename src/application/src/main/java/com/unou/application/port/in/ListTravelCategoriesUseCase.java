package com.unou.application.port.in;

import com.unou.application.dto.result.TravelResults.CategoryResult;
import java.util.List;

public interface ListTravelCategoriesUseCase {
    List<CategoryResult> guides();
    List<CategoryResult> tours();
}
