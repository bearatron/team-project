package use_case.sort_reviews;

/**
 * The order that a given truck's reviews are sorted by a rating category.
 * In both directions, reviews with no score in the chosen category come
 * last, and reviews with equal scores are ordered newest first.
 */
public enum SortDirection { HIGHEST_FIRST, LOWEST_FIRST }
