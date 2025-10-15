from playwright.sync_api import sync_playwright, Page, expect

def run_verification(page: Page):
    """
    Verifies the frontend application by navigating to different pages and taking screenshots.
    """
    # 1. Navigate to the homepage.
    page.goto("http://localhost:5173/")
    expect(page).to_have_title("securesnap")
    page.screenshot(path="jules-scratch/verification/01_homepage.png")

    # 2. Click the "Events" link and take a screenshot.
    page.get_by_role("link", name="Events").click()
    expect(page).to_have_url("http://localhost:5173/events")
    page.screenshot(path="jules-scratch/verification/02_eventspage.png")

    # 3. Click the "Settings" link and take a screenshot.
    page.get_by_role("link", name="Settings").click()
    expect(page).to_have_url("http://localhost:5173/settings")
    page.screenshot(path="jules-scratch/verification/03_settingspage.png")

if __name__ == "__main__":
    with sync_playwright() as p:
        browser = p.chromium.launch(headless=True)
        page = browser.new_page()
        run_verification(page)
        browser.close()
