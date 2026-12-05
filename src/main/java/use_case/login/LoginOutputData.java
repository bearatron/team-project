package use_case.login;

import entities.User;

/** Successful login result. */
public record LoginOutputData(User user) {
}
