#!/usr/bin/env python3
"""Adapt the checked-in realm for the production URL; keep secrets as env placeholders."""
import json
import os
import sys
from pathlib import Path
realm = json.loads(Path(sys.argv[1]).read_text())
app_url = os.environ['APP_URL']
for client in realm['clients']:
    if client.get('redirectUris'):
        client['redirectUris'] = [app_url + '/*']
    if client.get('webOrigins'):
        client['webOrigins'] = [app_url]
    attributes = client.get('attributes', {})
    if 'post.logout.redirect.uris' in attributes:
        attributes['post.logout.redirect.uris'] = app_url + '/*'
realm.setdefault('attributes', {})['frontendUrl'] = os.environ['AUTH_URL']
Path(sys.argv[2]).write_text(json.dumps(realm, indent=2) + '\n')
