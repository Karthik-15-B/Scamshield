from flask import Flask, request, jsonify
import requests

app = Flask(__name__)
# NOTE: Replace with your actual VirusTotal / Google Safe Browsing keys in deployment; never store keys in mobile app
VT_API_KEY = 'PUT_YOUR_KEY_HERE'

@app.route('/scan-url', methods=['POST'])
def scan_url():
    data = request.get_json() or {}
    url = data.get('url')
    if not url:
        return jsonify({'error': 'missing url'}), 400
    # Simplified: just echo back for now
    return jsonify({'url': url, 'verdict': 'unknown', 'note': 'Integrate VirusTotal / SafeBrowsing on server side.'})

if __name__ == '__main__':
    app.run(host='0.0.0.0', port=5000, debug=True)

