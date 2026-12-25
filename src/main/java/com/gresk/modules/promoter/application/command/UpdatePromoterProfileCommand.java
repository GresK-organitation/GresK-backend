package com.gresk.modules.promoter.application.command;

import java.util.Set;

/** @param musicalGenres nulo para dejar los que tiene */
public record UpdatePromoterProfileCommand(String name, String street, String city, String country, String description,
                                           Set<String> musicalGenres) {}
