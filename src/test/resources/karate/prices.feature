Feature: Get applicable price

  Background:
    * url 'http://localhost:' + karate.properties['karate.port']

  Scenario Outline: Returns price list <priceList> when applicationDate is <applicationDate>
    Given path 'prices'
    And param applicationDate = '<applicationDate>'
    And param productId = '35455'
    And param brandId = 1
    When method get
    Then status 200
    And match response ==
      """
      {
        productId: '35455',
        brandId: 1,
        priceList: <priceList>,
        startDate: '<startDate>',
        endDate: '<endDate>',
        price: <price>,
        currency: 'EUR'
      }
      """

    Examples:
      | applicationDate     | priceList | startDate           | endDate             | price |
      | 2020-06-14T10:00:00 | 1         | 2020-06-14T00:00:00 | 2020-12-31T23:59:59 | 35.50 |
      | 2020-06-14T16:00:00 | 2         | 2020-06-14T15:00:00 | 2020-06-14T18:30:00 | 25.45 |
      | 2020-06-14T21:00:00 | 1         | 2020-06-14T00:00:00 | 2020-12-31T23:59:59 | 35.50 |
      | 2020-06-15T10:00:00 | 3         | 2020-06-15T00:00:00 | 2020-06-15T11:00:00 | 30.50 |
      | 2020-06-16T21:00:00 | 4         | 2020-06-15T16:00:00 | 2020-12-31T23:59:59 | 38.95 |

  Scenario: Returns 404 when no price applies
    Given path 'prices'
    And param applicationDate = '2021-01-01T00:00:00'
    And param productId = '35455'
    And param brandId = 1
    When method get
    Then status 404
    And match response.status == 404
    And match response.title == '#string'
    And match response.detail contains 'productId=35455'
    And match response.detail contains 'brandId=1'

  Scenario: Returns 400 when applicationDate is missing
    Given path 'prices'
    And param productId = '35455'
    And param brandId = 1
    When method get
    Then status 400
    And match response.status == 400
    And match response.detail contains 'applicationDate'

  Scenario: Returns 400 when brandId is lower than 1
    Given path 'prices'
    And param applicationDate = '2020-06-14T10:00:00'
    And param productId = '35455'
    And param brandId = 0
    When method get
    Then status 400
    And match response.status == 400
    And match response.detail contains 'brandId'
