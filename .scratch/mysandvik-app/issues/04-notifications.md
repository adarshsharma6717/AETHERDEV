# 04: Notifications

**What to build:** The **User** opens Notifications from Home and sees a list with unread and read states, and can mark notifications as read. Data comes from a mock notifications repository that other features (such as sent **Pending Orders**) can add to.

**Blocked by:** 03

**Status:** ready-for-agent

- [ ] Screens N1 and N1b match the Figma (built without Figma access, see caveats)
- [x] Unread and read states are shown and marking read updates the list
- [x] Mock notifications repository exposes a way for other features to publish notifications
- [x] ViewModel tests cover listing and marking as read

**Caveats:** The Figma MCP call limit was still reached, so N1 and N1b were built from the design system and Home patterns, not read from the frames. Layout, copy and the seeded notifications are invented; re-check against Figma when access returns (ticket 12). Notification titles and messages are English mock data; labels and relative times are translated. The bell badge now follows unread notifications (removed from the Home summary, so Mponeng shows the same count). Notifications open full screen over the tab bar; Android system back is not wired yet. Other features publish via `NotificationPublisher` / `PublishNotificationUseCase`.
