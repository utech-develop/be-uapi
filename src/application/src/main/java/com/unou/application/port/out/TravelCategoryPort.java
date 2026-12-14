package com.unou.application.port.out;

import com.unou.domain.model.travel.TravelCategory;
import java.util.List;

public interface TravelCategoryPort {
    List<TravelCategory> guideCategories();
    List<TravelCategory> tourCategories();
}
