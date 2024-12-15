package com.ead.authuser.dto;

public record UserRecordDto(
  String username,
  String password,
  String oldPassword,
  String fullName,
  String phoneNumber,
  String imageUrl,
  String email
) { }