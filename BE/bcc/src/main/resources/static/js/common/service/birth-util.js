(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.service('birthUtilService', function() {
        
    		// 生年月日から年齢取得
    		this.getAge = function(year, month, day) {
    			
    			// 文字列型にした上でparseInt
			var _birth = parseInt("" + this.affixZero(year) + this.affixZero(month) + this.affixZero(day));

			// 本日の日付と比較
			var  today = new Date();
			var _today = parseInt("" + today.getFullYear() + this.affixZero(today.getMonth() + 1) + this.affixZero(today.getDate()));// 文字列型に明示変換後にparseInt
			var age = parseInt((_today - _birth) / 10000);
			
			return age;
    		}
    		
    		// zeropad
    		this.affixZero = function(int) {
    		    if (int < 10) int = "0" + int;
    		    return "" + int;
    		}
    });
})();