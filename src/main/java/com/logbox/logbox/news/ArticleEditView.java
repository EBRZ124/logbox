package com.logbox.logbox.news;

/** What the edit form needs about an existing article. */
public record ArticleEditView(Long id, String title, String content, String imageUrl) {
}
