(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.service('operationUtilService', function() {
        
    		// DOM上の一時領域を生成してクリップボードにコピーする
    		this.copyToClipboard = function(text) {
    			
    			// DOM上の一時領域に値を確保
    			var tmp = document.createElement('div');
    			tmp.appendChild(document.createElement('pre')).textContent = text;
    			
    			// 確保した領域の不可視化
    			tmp.style.position = 'fixed';
    			tmp.style.left = '-100%';
    			
    			// ドキュメントに追加
    			document.body.appendChild(tmp);
    			document.getSelection().selectAllChildren(tmp);
    			
    			// コピー実行(この値がtrueならコピー完了、falseなら失敗か対応していない）
    			var result = document.execCommand('copy');
    			
    			// 一時領域の削除
    			document.body.removeChild(tmp);
    			
    			return result;
    		}
    			
    })
			
})();