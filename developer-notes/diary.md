## Chuan Zhao
* CORS and Vite Proxy issue when deploying to Coder
* Date: 2025-12-03 
* Context: While the app's frontend was able to fetch from backend locally, it failed to do so when on Coder. It seems that Coder has proxy issues and CORS blocks frontend-backend connection.
* Options considered: Use Vite's proxy options to meet Coder's standard / Hardcode CORS allowed fields.
* Action taken: Use Vite's proxy options. Researched online for related information. Consulted GPT-5 for pros and cons. Spent half an hour to migrate frontend api call links from hardcoded values to proxy values.
* Evidence: console log :Access to fetch at 'https://8080--main--splitt-share--chzhao.coder.scss.tcd.ie/api/bill-split/users' from origin 'https://5173--main--splitt-share--chzhao.coder.scss.tcd.ie' has been blocked by CORS policy: Response to preflight request doesn't pass access control check: Redirect is not allowed for a preflight request.
* Outcome: The App was finally able to run on Coder, with complete frontend-backend communication.
* Reflection: The migration was painful due to that all api links in frontend were hardcoded, so I had to change all of them (around 30 links). Also, some backend endpoints were not strutured nicely. Some endpoints did not start with /api, causing troubles for Vite proxy to pick up those links. For my next project, I will use Vite proxy from the very beginning and have all my backend endpoints structured.
* Next steps: Continue to configure environmental issues that fails the app while on Coder.
## Mairead O'Dwyer

## Oliver Mitchell

## Alfred Folashade

## Maksim Viktorov

## Siddhi Srivastav
