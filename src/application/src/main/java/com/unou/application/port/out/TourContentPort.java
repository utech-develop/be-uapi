package com.unou.application.port.out;

import com.unou.application.dto.command.SaveTourContentCommand;

public interface TourContentPort { void save(SaveTourContentCommand command); }
