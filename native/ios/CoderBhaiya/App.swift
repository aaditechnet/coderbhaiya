import SwiftUI
import WebKit

@main
struct CoderBhaiyaApp: App {
    var body: some Scene { WindowGroup { LearningView() } }
}

struct LearningView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> LearningController { LearningController() }
    func updateUIViewController(_ controller: LearningController, context: Context) {}
}

final class LearningController: UIViewController, WKNavigationDelegate, WKUIDelegate {
    private let home = URL(string: "https://coderbhaiya.lovable.app")
    private let web = WKWebView(frame: .zero, configuration: WKWebViewConfiguration())
    private let spinner = UIActivityIndicatorView(style: .large)
    private let failure = UIStackView()
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = UIColor(red: 250/255, green: 252/255, blue: 1, alpha: 1)
        web.navigationDelegate = self; web.uiDelegate = self
        web.allowsBackForwardNavigationGestures = true
        web.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(web)
        NSLayoutConstraint.activate([
            web.leadingAnchor.constraint(equalTo: view.safeAreaLayoutGuide.leadingAnchor),
            web.trailingAnchor.constraint(equalTo: view.safeAreaLayoutGuide.trailingAnchor),
            web.topAnchor.constraint(equalTo: view.safeAreaLayoutGuide.topAnchor),
            web.bottomAnchor.constraint(equalTo: view.keyboardLayoutGuide.topAnchor)
        ])
        spinner.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(spinner)
        NSLayoutConstraint.activate([spinner.centerXAnchor.constraint(equalTo: view.centerXAnchor), spinner.centerYAnchor.constraint(equalTo: view.centerYAnchor)])
        let message = UILabel(); message.text = "Coder Bhaiya couldn't connect. Check your internet and try again."
        message.numberOfLines = 0; message.textAlignment = .center
        let retry = UIButton(type: .system); retry.setTitle("Retry", for: .normal)
        retry.addTarget(self, action: #selector(loadHome), for: .touchUpInside)
        failure.axis = .vertical; failure.spacing = 20
        failure.addArrangedSubview(message); failure.addArrangedSubview(retry)
        failure.backgroundColor = view.backgroundColor
        failure.translatesAutoresizingMaskIntoConstraints = false; failure.isHidden = true
        view.addSubview(failure)
        NSLayoutConstraint.activate([failure.centerXAnchor.constraint(equalTo: view.centerXAnchor), failure.centerYAnchor.constraint(equalTo: view.centerYAnchor), failure.widthAnchor.constraint(equalTo: view.widthAnchor, multiplier: 0.85)])
        loadHome()
    }
    @objc private func loadHome() {
        guard let home else { return }
        failure.isHidden = true; web.isHidden = false
        web.load(URLRequest(url: home))
    }
    func webView(_ webView: WKWebView, didStartProvisionalNavigation navigation: WKNavigation!) { spinner.startAnimating() }
    func webView(_ webView: WKWebView, didFinish navigation: WKNavigation!) { spinner.stopAnimating() }
    private func showFailure(_ error: Error) {
        if (error as NSError).code == NSURLErrorCancelled { return }
        spinner.stopAnimating(); web.isHidden = true; failure.isHidden = false
    }
    func webView(_ webView: WKWebView, didFailProvisionalNavigation navigation: WKNavigation!, withError error: Error) { showFailure(error) }
    func webView(_ webView: WKWebView, didFail navigation: WKNavigation!, withError error: Error) { showFailure(error) }
    func webView(_ webView: WKWebView, decidePolicyFor action: WKNavigationAction, decisionHandler: @escaping (WKNavigationActionPolicy) -> Void) {
        guard let url = action.request.url else { decisionHandler(.cancel); return }
        if action.targetFrame?.isMainFrame == false { decisionHandler(.allow); return }
        if url.scheme == "https", url.host == "coderbhaiya.lovable.app", action.targetFrame != nil { decisionHandler(.allow); return }
        if action.navigationType == .linkActivated, ["https", "mailto", "tel"].contains(url.scheme ?? "") { UIApplication.shared.open(url) }
        decisionHandler(.cancel)
    }
}
