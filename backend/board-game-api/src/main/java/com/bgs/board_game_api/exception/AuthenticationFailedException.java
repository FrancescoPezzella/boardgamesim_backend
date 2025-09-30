package com.bgs.board_game_api.exception;

public class AuthenticationFailedException extends RuntimeException {
  public AuthenticationFailedException(String message) { super(message);
  }
}
