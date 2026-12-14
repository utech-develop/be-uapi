package com.unou.application.port.in;

import com.unou.domain.model.travel.TravelCategory;
import java.util.List;

public interface ListTravelCategoriesUseCase {
    List<TravelCategory> guides();
    List<TravelCategory> tours();
}
