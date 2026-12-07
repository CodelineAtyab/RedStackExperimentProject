# Task #523 - Feedback CRUD API

## Spring Beans

A Spring Bean is an object that Spring creates and manages.

My controller bean is called `profileController`. I printed the bean names and checked that my controller was included.

## HTTP Methods

- GET: Used to read data.
- POST: Used to add new data.
- PUT: Used to update existing data.
- DELETE: Used to remove data.
- QUERY: Used to retrieve data with a request body without changing it.

## Missing ID

If the ID is not found, PUT and DELETE return 404 Not Found.

## Postman Testing

- Added two feedback items.
- Displayed both items.
- Updated one feedback message.
- Checked that the message was updated.
- Deleted one item.
- Checked that only one item remained.

## Client Testing

I tested all four HTTP methods using Unirest and received the responses in JSON format.

## Partner Testing

I tested with my partner in both directions, and both tests worked successfully.

## Blockers

No blockers.

The main challenge was managing the client and server projects and making sure the requests worked correctly between them.