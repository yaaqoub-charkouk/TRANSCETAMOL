# Transcetamol module tracker

We use this table to track the modules we’re building for ft_transcendence. We count a module’s points once we can demonstrate every requirement end to end.

| Module | Description / requirements | Backend | Frontend | Counted |
| --- | --- | --- | --- | --- |
| Major: Standard user management and authentication | Update profile information. Upload an avatar, with a default if none is provided. Add other users as friends and see their online status. Display user information on a profile page. | Ready. Profile and avatar APIs are implemented. Friendship and online/offline presence passed a two-account test. | In progress. Profile display and the default avatar work. Refetch after profile saves, link uploaded avatars, allow unrelated edits without phone verification, and connect friends and presence. | No (0/2) |
| Major: Allow users to interact with other users | Send and receive messages between users. View user information. Add and remove friends and see the friends list. | Ready for the subject minimum. Active care-team pairs can chat. Public doctor profiles and friendship APIs are implemented. | In progress. Connect chat, profile viewing and friend actions. Demonstrate two-way messaging and adding, listing and removing a friend with two signed-in accounts. | No (0/2) |
