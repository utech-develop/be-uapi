package com.unou.application.dto.command;

import java.util.UUID;

public record UpdateSampleCommand(UUID id, String name) { }
