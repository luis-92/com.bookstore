Feature: BookStore API End-to-End
  As an authenticated user
  I want to manage my book collection
  So that I can add, verify, and delete books

  Background:
    Given the API base URL is configured
    And I authenticate to BookStore with valid credentials

  @smoke @e2e
  Scenario: Add a book, verify it in my collection, and delete it
    When I get the list of available books
    And I choose a random ISBN from the list
    And I add the chosen book to my collection
    Then the response status should be 201    
    And the book should be present in my user collection
    When I delete the chosen book from my collection
    Then the response status should be 204
    And the book should not be present in my user collection
