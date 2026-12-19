package com.example.nl2sql.dto;

/** summarize is optional (default false): ask the model for a short plain-English summary of the rows. */
public record AskRequest(String question, Boolean summarize) { }
