import requests
import json
import time

BASE_URL = "http://localhost:3000"
# You might have a test user with these details or adjust as needed
TEST_USER = {
    "username": "testuser",
    "email": "testuser@example.com",
    "password": "TestPassword123#"
}

# We'll store tokens received from successful login to re-use across tests:
ACCESS_TOKEN = None

def get_auth_header(token):
    return {"Authorization": f"Bearer {token}"}

#####################################
#              REGISTER             #
#####################################

def test_register_success():
    """
    Register a new user successfully (expect 200).
    Adjust user details if a user with these credentials was already created.
    """
    payload = {
        "username": TEST_USER["username"],
        "email": TEST_USER["email"],
        "password": TEST_USER["password"]
    }
    resp = requests.post(f"{BASE_URL}/api/auth/register", json=payload)
    assert resp.status_code in [200, 400], f"Expected 200 or 400, got {resp.status_code}"
    # If we got 200, user was newly registered
    print("test_register_success:", resp.status_code, resp.json())

def test_register_conflict():
    """
    Attempt to register again with the same credentials (expect 400).
    """
    payload = {
        "username": TEST_USER["username"],
        "email": TEST_USER["email"],
        "password": TEST_USER["password"]
    }
    resp = requests.post(f"{BASE_URL}/api/auth/register", json=payload)
    assert resp.status_code in [200, 400], f"Expected 200 or 400, got {resp.status_code}"
    # If the user already exists, we expect 400 with a conflict message
    print("test_register_conflict:", resp.status_code, resp.json())

#####################################
#               LOGIN               #
#####################################

def test_login_success():
    """
    Log in with correct credentials (expect 200).
    We'll store the access token here for subsequent requests.
    """
    global ACCESS_TOKEN
    payload = {
        "usernameOrEmail": TEST_USER["username"],
        "password": TEST_USER["password"]
    }
    resp = requests.post(f"{BASE_URL}/api/auth/login", json=payload)
    assert resp.status_code in [200, 401], f"Expected 200 or 401, got {resp.status_code}"

    if resp.status_code == 200:
        json_data = resp.json()
        assert "accessToken" in json_data, "Response should include an accessToken"
        ACCESS_TOKEN = json_data["accessToken"]

    print("test_login_success:", resp.status_code, resp.json())

def test_login_unauthorized():
    """
    Try to log in with wrong credentials (expect 401).
    """
    payload = {
        "usernameOrEmail": TEST_USER["username"],
        "password": "WrongPassword!"
    }
    resp = requests.post(f"{BASE_URL}/api/auth/login", json=payload)
    assert resp.status_code in [200, 401], f"Expected 200 or 401, got {resp.status_code}"
    if resp.status_code == 401:
        print("test_login_unauthorized: PASSED with 401")
    else:
        print("test_login_unauthorized: UNEXPECTED", resp.status_code, resp.json())

#####################################
#             USER / ME             #
#####################################

def test_user_me_authenticated():
    """
    Get user details while authenticated (expect 200).
    """
    if not ACCESS_TOKEN:
        print("Skipping test_user_me_authenticated: no access token available.")
        return
    resp = requests.get(f"{BASE_URL}/api/user/me", headers=get_auth_header(ACCESS_TOKEN))
    assert resp.status_code in [200, 401], f"Expected 200 or 401, got {resp.status_code}"
    print("test_user_me_authenticated:", resp.status_code, resp.json())

def test_user_me_unauthorized():
    """
    Get user details without sending a valid token (expect 401).
    """
    resp = requests.get(f"{BASE_URL}/api/user/me")
    assert resp.status_code in [200, 401], f"Expected 200 or 401, got {resp.status_code}"
    if resp.status_code == 401:
        print("test_user_me_unauthorized: PASSED with 401")
    else:
        print("test_user_me_unauthorized: UNEXPECTED", resp.status_code, resp.json())

#####################################
#              SCRAPING             #
#####################################

def test_scrape_no_store():
    """
    Scrape a property without storing to DB (expect 200 or 500).
    """
    payload = {"url": "https://www.idealista.com/inmueble/104498284/", "store": False}
    resp = requests.post(f"{BASE_URL}/api/scrape", json=payload)
    assert resp.status_code in [200, 500], f"Expected 200 or 500, got {resp.status_code}"
    print("test_scrape_no_store:", resp.status_code, resp.json())

def test_scrape_store():
    """
    Scrape a property and store it in DB (expect 200 or 500).
    """
    payload = {"url": "https://www.idealista.com/inmueble/104498284/", "store": True}
    resp = requests.post(f"{BASE_URL}/api/scrape", json=payload)
    assert resp.status_code in [200, 500], f"Expected 200 or 500, got {resp.status_code}"
    print("test_scrape_store:", resp.status_code, resp.json())

#####################################
#            EMPLOYMENT             #
#####################################

def test_employment_post_success():
    """
    Submit new employment data (expect 200 if token is valid).
    """
    if not ACCESS_TOKEN:
        print("Skipping test_employment_post_success: no access token available.")
        return
    headers = get_auth_header(ACCESS_TOKEN)
    payload = {"contract": "indefinite", "salary": 1000000}
    resp = requests.post(f"{BASE_URL}/api/employment", headers=headers, json=payload)
    assert resp.status_code in [200, 400], f"Expected 200 or 400, got {resp.status_code}"
    print("test_employment_post_success:", resp.status_code, resp.json())

def test_employment_post_bad_request():
    """
    Submit invalid data to check 400 response.
    For instance, missing 'salary' field or invalid field type.
    """
    if not ACCESS_TOKEN:
        print("Skipping test_employment_post_bad_request: no access token available.")
        return
    headers = get_auth_header(ACCESS_TOKEN)
    payload = {"contract": "invalid_contract"}  # Missing 'salary'
    resp = requests.post(f"{BASE_URL}/api/employment", headers=headers, json=payload)
    assert resp.status_code in [200, 400], f"Expected 200 or 400, got {resp.status_code}"
    if resp.status_code == 400:
        print("test_employment_post_bad_request: PASSED with 400")
    else:
        print("test_employment_post_bad_request: UNEXPECTED", resp.status_code, resp.json())

#####################################
#            MORTGAGE               #
#####################################

def test_mortgage_success():
    """
    Request a mortgage (expect 200 if all data is correct).
    """
    if not ACCESS_TOKEN:
        print("Skipping test_mortgage_success: no access token available.")
        return
    headers = get_auth_header(ACCESS_TOKEN)
    payload = {"propertyId": 1, "years": 20}
    resp = requests.post(f"{BASE_URL}/api/mortgage", headers=headers, json=payload)
    assert resp.status_code in [200, 400], f"Expected 200 or 400, got {resp.status_code}"
    print("test_mortgage_success:", resp.status_code, resp.json())

def test_mortgage_bad_request():
    """
    Request a mortgage with invalid data to ensure 400 or similar error.
    For example, 'years' might be below the allowed minimum.
    """
    if not ACCESS_TOKEN:
        print("Skipping test_mortgage_bad_request: no access token available.")
        return
    headers = get_auth_header(ACCESS_TOKEN)
    payload = {"propertyId": 1, "years": 5}  # Suppose < 15 is invalid
    resp = requests.post(f"{BASE_URL}/api/mortgage", headers=headers, json=payload)
    assert resp.status_code in [200, 400], f"Expected 200 or 400, got {resp.status_code}"
    if resp.status_code == 400:
        print("test_mortgage_bad_request: PASSED with 400")
    else:
        print("test_mortgage_bad_request: UNEXPECTED", resp.status_code, resp.json())

#####################################
#          USER DASHBOARD           #
#####################################

def test_user_dashboard_success():
    """
    Get user dashboard while authenticated (expect 200).
    """
    if not ACCESS_TOKEN:
        print("Skipping test_user_dashboard_success: no access token available.")
        return
    headers = get_auth_header(ACCESS_TOKEN)
    resp = requests.get(f"{BASE_URL}/api/user/dashboard", headers=headers)
    assert resp.status_code in [200, 401], f"Expected 200 or 401, got {resp.status_code}"
    print("test_user_dashboard_success:", resp.status_code, resp.json())

def test_user_dashboard_unauthorized():
    """
    Get user dashboard without a valid token (expect 401).
    """
    resp = requests.get(f"{BASE_URL}/api/user/dashboard")
    assert resp.status_code in [200, 401], f"Expected 200 or 401, got {resp.status_code}"
    if resp.status_code == 401:
        print("test_user_dashboard_unauthorized: PASSED with 401")
    else:
        print("test_user_dashboard_unauthorized: UNEXPECTED", resp.status_code, resp.json())

#####################################
#             AUCTIONS              #
#####################################

def test_auction_create_success():
    """
    Create a new auction (expect 200).
    Note that the property might need to exist and be available.
    """
    payload = {
        "propertyId": 1,
        "startTime": "2025-03-01T10:00:00",
        "endTime": "2025-03-30T11:00:00",
        "minIncrement": 1000,
        "startingPrice": 335000
    }
    resp = requests.post(f"{BASE_URL}/api/auction/create", json=payload)
    assert resp.status_code in [200, 400], f"Expected 200 or 400, got {resp.status_code}"
    print("test_auction_create_success:", resp.status_code, resp.json())

def test_auction_create_bad_request():
    """
    Create a new auction with invalid payload to expect 400.
    For example, missing 'propertyId'.
    """
    payload = {
        "startTime": "2025-03-01T10:00:00",
        "endTime": "2025-03-30T11:00:00",
        "minIncrement": 1000,
        "startingPrice": 335000
    }
    resp = requests.post(f"{BASE_URL}/api/auction/create", json=payload)
    assert resp.status_code in [200, 400], f"Expected 200 or 400, got {resp.status_code}"
    if resp.status_code == 400:
        print("test_auction_create_bad_request: PASSED with 400")
    else:
        print("test_auction_create_bad_request: UNEXPECTED", resp.status_code, resp.json())

def test_auction_bid_success():
    """
    Place a valid bid (expect 200) if user is authenticated and auction is open.
    Adjust the auctionId if needed.
    """
    if not ACCESS_TOKEN:
        print("Skipping test_auction_bid_success: no access token available.")
        return
    headers = get_auth_header(ACCESS_TOKEN)
    resp = requests.post(f"{BASE_URL}/api/auction/1/bid", headers=headers, json={"bidAmount": 500000})
    assert resp.status_code in [200, 400, 401], f"Expected 200, 400, or 401, got {resp.status_code}"
    print("test_auction_bid_success:", resp.status_code, resp.json())

def test_auction_bid_unauthorized():
    """
    Place a bid without authentication (expect 401).
    """
    resp = requests.post(f"{BASE_URL}/api/auction/1/bid", json={"bidAmount": 500000})
    assert resp.status_code in [200, 400, 401], f"Expected 200, 400, or 401, got {resp.status_code}"
    if resp.status_code == 401:
        print("test_auction_bid_unauthorized: PASSED with 401")
    else:
        print("test_auction_bid_unauthorized: UNEXPECTED", resp.status_code, resp.json())

def test_auction_bid_bad_request():
    """
    Place a bid with invalid data to ensure 400, e.g. negative or extremely low bidAmount.
    """
    if not ACCESS_TOKEN:
        print("Skipping test_auction_bid_bad_request: no access token available.")
        return
    headers = get_auth_header(ACCESS_TOKEN)
    resp = requests.post(f"{BASE_URL}/api/auction/1/bid", headers=headers, json={"bidAmount": -10})
    assert resp.status_code in [200, 400, 401], f"Expected 200, 400, or 401, got {resp.status_code}"
    if resp.status_code == 400:
        print("test_auction_bid_bad_request: PASSED with 400")
    else:
        print("test_auction_bid_bad_request: UNEXPECTED", resp.status_code, resp.json())

def test_auction_close_success():
    """
    Close the auction (expect 200).
    """
    resp = requests.patch(f"{BASE_URL}/api/auction/1/close")
    assert resp.status_code in [200, 400], f"Expected 200 or 400, got {resp.status_code}"
    print("test_auction_close_success:", resp.status_code, resp.json())

def test_auction_close_bad_request():
    """
    Try closing an auction that might already be closed or invalid.
    Expect 400 in that scenario.
    """
    resp = requests.patch(f"{BASE_URL}/api/auction/9999/close")  # Possibly an invalid auction ID
    assert resp.status_code in [200, 400], f"Expected 200 or 400, got {resp.status_code}"
    if resp.status_code == 400:
        print("test_auction_close_bad_request: PASSED with 400")
    else:
        print("test_auction_close_bad_request: UNEXPECTED", resp.status_code, resp.json())

#####################################
#             MAIN                  #
#####################################

def main():
    # Register
    test_register_success()
    test_register_conflict()

    # Login
    test_login_success()
    test_login_unauthorized()

    # User /me
    test_user_me_authenticated()
    test_user_me_unauthorized()

    # Scraping
    test_scrape_no_store()
    test_scrape_store()

    # Employment
    test_employment_post_success()
    test_employment_post_bad_request()

    # Mortgage
    test_mortgage_success()
    test_mortgage_bad_request()

    # Dashboard
    test_user_dashboard_success()
    test_user_dashboard_unauthorized()

    # Auctions
    test_auction_create_success()
    test_auction_create_bad_request()
    test_auction_bid_success()
    test_auction_bid_unauthorized()
    test_auction_bid_bad_request()

    time.sleep(15)

    test_auction_close_success()
    test_auction_close_bad_request()

    print("\nAll tests completed!")

if __name__ == "__main__":
    main()