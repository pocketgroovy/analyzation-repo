(function(){
    'use strict';
    var app = angular.module('BijinApp');
    app.controller('ToDoListController',["$scope", "$localStorage" , "$http", "$window", "$timeout",
        function($scope, $localStorage, $http, $window, $timeout){
            var ctrl = this;
            //localStorageを初期化
            $scope.$storage = $localStorage.$default({
              job: null
            });
            /**
             * ページ変更
             */
            ctrl.changePage = function(todo) {
            	if (todo.todoType === 2) {
                	const job = {
                    		jobToken: todo.jobToken,
                    		jobName: todo.jobName,
                    		jobDetailUrl: todo.url
                    };
                    $scope.$storage.job = job
                    $timeout(function () {
                        $window.location.pathname = '/cast/report/';
                      },1000);
            	} else {
                    $window.location = todo.url;
            	}
            }


        }]);
})();
