(function(){
    'use strict';

    // underscore.js モジュール作成
    angular.module('underscore', []).factory('_', function() {
        return _;
    });

    // Growth Cloud メインアプリケーション作成
    angular.module('BijinApp', ['ngResource', 'ngRoute', 'underscore', 'ui.bootstrap', 'blockUI', 'ngAnimate', 'ngSanitize','ngStorage', 'ngRateIt','slick','filters','ja.qr']);

    var app = angular.module('BijinApp');

    app.config(['$locationProvider', function($locationProvider) {
			$locationProvider.html5Mode({
        enabled: true,
        requireBase: false,
			  rewriteLinks: false
			});
    }]);
    
    app.controller('NavigationController',["$scope", "$modal", "$location", "$window",'$localStorage', 'clientResource', 'errorHandler', 
     function($scope, $modal, $location, $window,$localStorage, clientResource, errorHandler){
      var ctrl = this;

      ctrl.redirectLink = function(link) {
        var linkHref = $window.location.pathname;
        var param = $window.location.search;
        if(linkHref === ("/client/cast-offer") || linkHref.includes("/client/cast-offer/2/") || linkHref.includes("/client/cast-offer/1/")
        || linkHref.includes("/client/cast-offer/3/") || linkHref === ("/client/recruitment/")
        || linkHref.includes("/client/recruitment/1/") || linkHref.includes("/client/recruitment/2/")
        || ($window.location.href.includes("/client/recruitment/") && param === "?mode=edit")
        || linkHref.includes("/client/recruitment/3/")) {
            $modal.open({
                templateUrl: 'redirect_confirm_modal',
                controller: function ($scope, $modalInstance) {
                    $scope.ok = function () {
                        // キーワード検索フォームに値が入力されているか判定
                        $window.location.href = link;
                    };

                    $scope.close = function () {
                        $modalInstance.close();
                    };
                },
                size: 'md'
            })
        } else {
            $window.location.href = link;
        }
    }

      ctrl.pageChange = function(path){
        $localStorage.$reset();
        $window.location.pathname = path;
      };


      ctrl.getClient = function() {
		clientResource.getClient({}, function (data) {
			ctrl.client = data;
		})
      }, function (err) {
    	  	errorHandler.handle(err);
		console.log(err);
      };

    }]);
    
    
    angular.module('filters', []).filter('zeropad', function() {
    	return function(input, n) {
    		if(input === undefined)
    			input = ""
    		if(input.length >= n)
    			return input
    		var zeros = "0".repeat(n);
    		return (zeros + input).slice(-1 * n)
    	};
    });    
    

})();
