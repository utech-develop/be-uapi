package com.unou.presentation.rest.mapper;

import com.unou.application.dto.command.CreateSampleCommand;
import com.unou.application.dto.command.UpdateSampleCommand;
import com.unou.application.dto.result.SampleResult;
import com.unou.presentation.rest.request.CreateSampleRequest;
import com.unou.presentation.rest.response.SampleResponse;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SampleRestMapper {

    CreateSampleCommand toCommand(CreateSampleRequest request);

    UpdateSampleCommand toCommand(java.util.UUID id, CreateSampleRequest request);

    SampleResponse toResponse(SampleResult result);
}
